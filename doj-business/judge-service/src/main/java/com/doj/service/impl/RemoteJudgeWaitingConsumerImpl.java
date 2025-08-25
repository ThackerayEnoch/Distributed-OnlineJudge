package com.doj.service.impl;

import com.doj.constant.JudgeConstants;
import com.doj.pojo.dao.JudgeMapperService;
import com.doj.pojo.dto.ToJudgeDTO;
import com.doj.pojo.domain.RemoteJudgeAccount;
import com.doj.service.JudgeMQSender;
import com.doj.service.RemoteJudgeWaitingConsumer;
import com.doj.utils.RemoteAccountChooseUtil;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;

import java.io.IOException;

/**
 * 远程判题等待账户分配消费者实现类
 *
 * @author ThackerayEnoch
 * @since 2025/8/19
 */
@Slf4j
@Service
@RequiredArgsConstructor
@RabbitListener(queues = "RemoteJudgeWaitingQueue")
public class RemoteJudgeWaitingConsumerImpl implements RemoteJudgeWaitingConsumer {

    private final RemoteAccountChooseUtil remoteAccountChooseUtil;
    private final JudgeMQSender judgeMQSender;
    private final JudgeMapperService judgeMapperService;

    /**
     * 监听等待队列，处理账户分配
     */
    @RabbitHandler
    public void judgeRequestConsumer(ToJudgeDTO judgeRequest, Channel channel,
                                     @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) throws IOException {
        try {
            log.info("接收到等待账户分配的远程判题请求: {}", judgeRequest.getJudge().getPId());
            processWaitingJudgeRequest(judgeRequest);
            channel.basicAck(deliveryTag, false);
        } catch (Exception e) {
            log.error("处理等待账户分配的判题请求时发生异常: 题目ID={}",
                    judgeRequest != null && judgeRequest.getJudge() != null ? judgeRequest.getJudge().getPId() : "unknown", e);
             channel.basicNack(deliveryTag, false, true);
        }
    }

    @Override
    public void processWaitingJudgeRequest(ToJudgeDTO judgeRequest) {
        log.info("开始处理等待账户分配的远程判题请求: {}", judgeRequest.getJudge().getPId());

        try {
            // 获取远程OJ类型
            String remoteOjAccountType = judgeRequest.getRemoteJudgeProblem().split("-")[0];
            String username = judgeRequest.getJudge().getVjudgeUsername();
            Boolean isNeedAccountRejudge = judgeRequest.getIsHasSubmitIdRemoteReJudge() && "POJ".equals(remoteOjAccountType);

            // 尝试分配远程OJ账户（包含循环等待逻辑）
            RemoteJudgeAccount account = remoteAccountChooseUtil.chooseRemoteAccount(
                    remoteOjAccountType, username, isNeedAccountRejudge);

            if (account != null) {
                // 账户分配成功，将请求发送到正式的判题队列
                judgeRequest.setUsername(account.getUsername());
                judgeRequest.setPassword(account.getPassword());
                judgeMQSender.sendRemoteJudgeRequest(judgeRequest);
                log.info("账户分配成功，已发送到判题队列: 题目ID={}, 账户={}",
                        judgeRequest.getJudge().getPId(), account.getUsername());
            } else {
                // 账户分配失败，记录错误
                log.error("远程判题账户分配失败，超出最大重试次数: 题目ID={}, OJ类型={}",
                        judgeRequest.getJudge().getPId(), remoteOjAccountType);

                // 更新判题状态为失败
                judgeMapperService.updateOtherTable(judgeRequest.getJudge().getSubmitId(),
                        judgeRequest.getJudge().getCid(),
                        JudgeConstants.SUBMITTED_FAILED, "没有可用的远程OJ账户，无法处理判题请求");
            }

        } catch (Exception e) {
            log.error("处理等待账户分配的判题请求时发生异常: 题目ID={}",
                    judgeRequest.getJudge().getPId(), e);
            // 异常情况下更新判题状态为失败
            try {
                judgeMapperService.updateOtherTable(judgeRequest.getJudge().getSubmitId(),
                        judgeRequest.getJudge().getCid(),
                        JudgeConstants.SUBMITTED_FAILED, "处理判题请求时发生异常: " + e.getMessage());
            } catch (Exception updateException) {
                log.error("更新判题状态失败", updateException);
            }
        }
    }
}
