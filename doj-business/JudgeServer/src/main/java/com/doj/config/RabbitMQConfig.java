package com.doj.config;

import com.doj.dto.ToJudgeDTO;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

/**
 * @author ThackerayEnoch
 */
@Configuration
public class RabbitMQConfig {

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
         DefaultJackson2JavaTypeMapper typeMapper = new DefaultJackson2JavaTypeMapper();
        // 配置类型映射
        Map<String, Class<?>> idClassMapping = new HashMap<>();
        idClassMapping.put("com.doj.pojo.dto.ToJudgeDTO", ToJudgeDTO.class);
        typeMapper.setIdClassMapping(idClassMapping);

        converter.setJavaTypeMapper(typeMapper);

        typeMapper.setTrustedPackages("*"); // 信任所有包
        converter.setJavaTypeMapper(typeMapper);
        return converter;
    }

}