package com.doj.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @author ThackerayEnoch
 */
@Data
@ConfigurationProperties(prefix = "nacos.config")
public class NacosConfigProperties {
    @Value("${spring.cloud.nacos.server-addr}")
    private String serverAddr;
    @Value("${spring.cloud.nacos.discovery.namespace}")
    private String namespace;
    @Value("${spring.cloud.nacos.discovery.group}")
    private String group = "DEFAULT_GROUP";
}
