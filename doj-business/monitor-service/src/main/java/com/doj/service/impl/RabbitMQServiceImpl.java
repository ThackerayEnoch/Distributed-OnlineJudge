package com.doj.service.impl;

import com.doj.service.RabbitMQService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.stereotype.Service;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/3/24 14:23
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RabbitMQServiceImpl implements RabbitMQService {
    private final RabbitAdmin rabbitAdmin;

    @Override
     public int getQueueMessageCount(String queueName) {
        // 获取队列属性
        var properties = rabbitAdmin.getQueueProperties(queueName);
        if (ObjectUtils.isEmpty(properties)) {
            return -1;
        }
        return (int) properties.get(RabbitAdmin.QUEUE_MESSAGE_COUNT);
    }
}
