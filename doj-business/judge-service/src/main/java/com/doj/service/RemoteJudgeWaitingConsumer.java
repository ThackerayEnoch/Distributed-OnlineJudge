package com.doj.service;
import com.rabbitmq.client.Channel;
import com.doj.pojo.dto.ToJudgeDTO;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;

/**
 * 远程判题等待账户分配消费者接口
 *
 * @author ThackerayEnoch
 * @since 2025/8/19
 */
public interface RemoteJudgeWaitingConsumer {

    /**
     * 处理等待账户分配的远程判题请求
     * @param judgeRequest 判题请求
     */
    void processWaitingJudgeRequest(ToJudgeDTO judgeRequest);
}
