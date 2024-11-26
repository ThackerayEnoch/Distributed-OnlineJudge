package com.wcfs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 邮箱微服务模块启动类
 * 直接Copy
 * @author ThackerayEnoch
 */
@EnableDiscoveryClient
@SpringBootApplication
@EnableFeignClients
public class DemoServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(DemoServiceApplication.class, args);
    }
}