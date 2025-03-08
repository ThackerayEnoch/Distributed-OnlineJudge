package com.doj.service;

import com.doj.dto.ToJudgeDTO;
import com.rabbitmq.client.Channel;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;

import java.io.IOException;

/**
 * RabbitMQ消费者接口
 * @author ThackerayEnoch
 * @since 2025/1/10 15:02
 **/
public interface JudgeMQReceiver {
    void judgeRequestConsumer(ToJudgeDTO judgeRequest, Channel channel,
                                     @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) throws IOException;
    void executeJudging(ToJudgeDTO judgeRequest);
}
