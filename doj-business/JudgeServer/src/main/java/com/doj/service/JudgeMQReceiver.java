package com.doj.service;

import com.doj.dto.ToJudgeDTO;

/**
 * RabbitMQ消费者接口
 * @author ThackerayEnoch
 * @since 2025/1/10 15:02
 **/
public interface JudgeMQReceiver {
    void judgeRequestConsumer(ToJudgeDTO judgeRequest);
    void executeJudging(ToJudgeDTO judgeRequest);
}
