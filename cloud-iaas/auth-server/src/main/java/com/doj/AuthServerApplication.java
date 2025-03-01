package com.doj;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 认证授权服务模块启动类
 *
 * @author ThackerayEnoch
 * @since 2024/10/13 20:07
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableScheduling
public class AuthServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(AuthServerApplication.class, args);
    }
}
