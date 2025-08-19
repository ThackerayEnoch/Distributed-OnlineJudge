package com.doj.service.impl;

import com.doj.common.entity.Judge;
import com.doj.dto.ToJudgeDTO;
import com.doj.service.JudgeMQReceiver;
import com.doj.service.JudgeService;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Objects;

/**
 * RabbitMQ消费者接口实现类
 *
 * @author ThackerayEnoch
 * @since 2025/1/10 15:05
 */
@Slf4j
@Service
@RabbitListener(queues = "JudgeTaskQueue",ackMode = "MANUAL")//监听的队列名称 TestDirectQueue
public class JudgeMQReceiverImpl implements JudgeMQReceiver {

    @Value("${hoj.judge.token}")
    private String judgeToken;

    @Autowired
    private JudgeService judgeService;


    @Override
    @RabbitHandler
    public void judgeRequestConsumer(ToJudgeDTO judgeRequest, Channel channel,
                                     @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) throws IOException {
        try {
            executeJudging(judgeRequest);
            // 处理成功后确认
            channel.basicAck(deliveryTag, false);
        } catch (Exception e) {
            log.error("Judge task failed: {}", e.getMessage(), e);
            // 失败后重新入队
            channel.basicNack(deliveryTag, false, true);
        }
    }

    @Override
    public void executeJudging(ToJudgeDTO judgeRequest) {
        if (!Objects.equals(judgeRequest.getToken(), judgeToken)) {
            log.atError().log("对不起！您使用的判题服务调用凭证不正确！访问受限！");
            return;
        }
        Judge judge = judgeRequest.getJudge();
        if (judge == null || judge.getSubmitId() == null || judge.getUId() == null || judge.getDisplayPid() == null) {
            log.atError().log("调用参数错误！请检查您的调用参数！");
            return;
        }
        log.atInfo().log("判题服务接收到评测请求：{}", judge);
        try {
            judgeService.judge(judge);
        } catch (Exception e) {
            log.atError().log("判题服务评测异常：{}", e.getMessage());
        }
        log.atInfo().log("判题服务评测完成：{}", judge);
    }
}
