package com.doj;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 网关服务模块启动类
 * @author ThackerayEnoch
 * @since 2024/10/13 15:56
 */
@EnableDiscoveryClient
@SpringBootApplication
@EnableScheduling
@MapperScan("com.doj.mapper")  // 指定你的 Mapper 接口所在的包
public class GatewayServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(GatewayServerApplication.class, args);
    }
}
