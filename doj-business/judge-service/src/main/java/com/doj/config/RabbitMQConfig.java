package com.doj.config;

import com.doj.pojo.dto.ToJudgeDTO;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

/**
 * RabbitMQ配置
 *
 * @author ThackerayEnoch
 * @since 2025/1/12 18:36
 **/
@Configuration
public class RabbitMQConfig {

    //队列 起名：JudgeTaskQueue
    @Bean
    public Queue JudgeTaskQueue() {
        // durable:是否持久化,默认是false,持久化队列：会被存储在磁盘上，当消息代理重启时仍然存在，暂存队列：当前连接有效
        // exclusive:默认也是false，只能被当前创建的连接使用，而且当连接关闭后队列即被删除。此参考优先级高于durable
        // autoDelete:��否自动删除，当没有生产者���者消费者使用此队列，该队列会自动删除。
        //   return new Queue("TestDirectQueue",true,true,false);

        //一般设置一下队列的持久化就好,其余两个就是默认false
        return new Queue("JudgeTaskQueue", true);
    }

    @Bean
    public Queue remoteJudgeTaskQueue() {
        return new Queue("RemoteJudgeTaskQueue", true);
    }

    // 等待账户分配的队列
    @Bean
    public Queue remoteJudgeWaitingQueue() {
        Map<String, Object> args = new HashMap<>();
        args.put("x-max-priority", 10);
        return QueueBuilder.durable("RemoteJudgeWaitingQueue")
                .withArguments(args)
                .build();
    }

    //Direct交换机 起名：TestDirectExchange
    @Bean
    DirectExchange JudgeTaskExchange() {
        //  return new DirectExchange("TestDirectExchange",true,true);
        return new DirectExchange("JudgeTaskExchange", true, false);
    }

    @Bean
    DirectExchange remoteJudgeTaskExchange() {
        return new DirectExchange("RemoteJudgeTaskExchange", true, false);
    }

    // 等待账户分配的交换机
    @Bean
    DirectExchange remoteJudgeWaitingExchange() {
        return new DirectExchange("RemoteJudgeWaitingExchange", true, false);
    }

    //绑定  将队列和交换机绑定, 并设置用于匹配键：TestDirectRouting
    @Bean
    Binding bindingDirect() {
        return BindingBuilder.bind(JudgeTaskQueue()).to(JudgeTaskExchange()).with("JudgeTaskRouting");
    }

    @Bean
    Binding remoteJudgeBindingDirect() {
        return BindingBuilder.bind(remoteJudgeTaskQueue()).to(remoteJudgeTaskExchange()).with("RemoteJudgeTaskRouting");
    }

    // 绑定等待队列
    @Bean
    Binding remoteJudgeWaitingBinding() {
        return BindingBuilder.bind(remoteJudgeWaitingQueue()).to(remoteJudgeWaitingExchange()).with("RemoteJudgeWaitingRouting");
    }


    @Bean
    DirectExchange lonelyDirectExchange() {
        return new DirectExchange("lonelyDirectExchange");
    }


    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public org.springframework.amqp.rabbit.core.RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        org.springframework.amqp.rabbit.core.RabbitTemplate rabbitTemplate = new org.springframework.amqp.rabbit.core.RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jackson2JsonMessageConverter());
        return rabbitTemplate;
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        DefaultJackson2JavaTypeMapper typeMapper = new DefaultJackson2JavaTypeMapper();
        // 配置类型映射
        Map<String, Class<?>> idClassMapping = new HashMap<>();
        idClassMapping.put("com.doj.pojo.dto.ToJudgeDTO", ToJudgeDTO.class);
        typeMapper.setIdClassMapping(idClassMapping);

        converter.setJavaTypeMapper(typeMapper);
        // 信任所有包
        typeMapper.setTrustedPackages("*");
        converter.setJavaTypeMapper(typeMapper);
        return converter;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(ConnectionFactory connectionFactory, Jackson2JsonMessageConverter messageConverter) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setAcknowledgeMode(AcknowledgeMode.MANUAL);
        factory.setMessageConverter(messageConverter);
        // 限制每个消费者最多处理1条未确认消息
        factory.setPrefetchCount(1);
        // 控制最大并发消费者数为CPU核心数的两倍
        factory.setConcurrentConsumers(1);
        return factory;
    }
}