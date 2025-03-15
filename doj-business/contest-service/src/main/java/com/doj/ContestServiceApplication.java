package com.doj;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/1/10 20:44
 */
@EnableDiscoveryClient
@SpringBootApplication
@EnableAsync
@EnableScheduling // 启用定时任务
@EnableCaching
public class ContestServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ContestServiceApplication.class, args);
    }
}