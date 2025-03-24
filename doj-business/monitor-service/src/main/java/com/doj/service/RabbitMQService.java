package com.doj.service;

public interface RabbitMQService {
    int getQueueMessageCount(String queueName);
}
