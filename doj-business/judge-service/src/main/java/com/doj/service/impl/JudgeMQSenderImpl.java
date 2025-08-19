package com.doj.service.impl;

import com.doj.pojo.dto.ToJudgeDTO;
import com.doj.service.JudgeMQSender;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * MQ发送者接口实现类
 *
 * @author ThackerayEnoch
 * @since 2025/1/10 15:19
 */
@Slf4j
@Service
public class JudgeMQSenderImpl implements JudgeMQSender {
    @Autowired
    RabbitTemplate rabbitTemplate;

    /**
     * 发送判题请求
     */
    @Override
    public void sendJudgeRequest(ToJudgeDTO judgeRequest) {
        rabbitTemplate.convertAndSend("JudgeTaskExchange", "JudgeTaskRouting", judgeRequest);
        log.atInfo().log("Sent judge request: " + judgeRequest.getJudge().getPId());
    }

    @Override
    public void sendRemoteJudgeRequest(ToJudgeDTO judgeRequest) {
        rabbitTemplate.convertAndSend("RemoteJudgeTaskExchange", "RemoteJudgeTaskRouting", judgeRequest);
        log.atInfo().log("Sent remote judge request: " + judgeRequest.getJudge().getPId());
    }

    @Override
    public void sendRemoteJudgeWaitingRequest(ToJudgeDTO judgeRequest) {
        rabbitTemplate.convertAndSend("RemoteJudgeWaitingExchange", "RemoteJudgeWaitingRouting", judgeRequest);
        log.atInfo().log("Sent remote judge waiting request: " + judgeRequest.getJudge().getPId());
    }

    @Override
    public void sendRemoteHighPriorityJudgeWaitingRequest(ToJudgeDTO judgeRequest) {
        rabbitTemplate.convertAndSend("RemoteJudgeWaitingExchange", "RemoteJudgeWaitingRouting", judgeRequest);
        log.atInfo().log("Sent high priority remote judge waiting request: " + judgeRequest.getJudge().getPId());
    }
}
