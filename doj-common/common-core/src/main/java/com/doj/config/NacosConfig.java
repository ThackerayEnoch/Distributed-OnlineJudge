package com.doj.config;


import com.alibaba.nacos.api.NacosFactory;
import com.alibaba.nacos.api.exception.NacosException;
import com.alibaba.nacos.api.naming.NamingService;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import oshi.SystemInfo;

import java.util.Properties;

/**
 * @author ThackerayEnoch
 */
@Configuration
@EnableConfigurationProperties(NacosConfigProperties.class)
public class NacosConfig {
    @Bean
    public NamingService nacosNamingService(NacosConfigProperties nacosConfig) throws NacosException, NacosException {
        Properties properties = new Properties();
        properties.setProperty("serverAddr", nacosConfig.getServerAddr());
        properties.setProperty("namespace", nacosConfig.getNamespace());
        properties.setProperty("group", nacosConfig.getGroup());
        return NacosFactory.createNamingService(properties);
    }

    @Bean
    public SystemInfo systemInfo() {
        return new SystemInfo();
    }
}
