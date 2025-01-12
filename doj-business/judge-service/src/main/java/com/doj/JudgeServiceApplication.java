package com.doj;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Judge模块启动类
 * @author ThackerayEnoch
 * @since 2025/1/10 20:42
 */
@EnableDiscoveryClient
@SpringBootApplication
@EnableTransactionManagement
@EnableRetry
@MapperScan("com.doj.pojo.mapper")
public class JudgeServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(JudgeServiceApplication.class, args);
    }
}
