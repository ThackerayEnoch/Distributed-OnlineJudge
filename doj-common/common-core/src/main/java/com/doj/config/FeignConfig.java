package com.doj.config;

import feign.Logger;
import feign.codec.Decoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author ThackerayEnoch
 */
@Configuration
public class FeignConfig {
    @Bean
    public Decoder customDecoder() {
        return new FeignDecoder();
    }

    @Bean
    public Logger.Level feignLoggerLevel() {
        return Logger.Level.BASIC;
    }
}
