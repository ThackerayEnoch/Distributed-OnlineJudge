package com.doj;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/1/2 13:47
 */
@EnableDiscoveryClient
@SpringBootApplication
@EnableFeignClients
@EnableCaching
@EnableScheduling // 启用定时任务
public class ProblemServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProblemServiceApplication.class, args);
    }
}
