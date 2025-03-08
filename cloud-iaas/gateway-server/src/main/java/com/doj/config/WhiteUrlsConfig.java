package com.doj.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import oshi.SystemInfo;

import java.util.List;

/**
 * 请求白名单配置类
 * @author ThackerayEnoch
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Component
@ConfigurationProperties(prefix = "gateway.white")
@RefreshScope
public class WhiteUrlsConfig {

    /**
     * 放行的路径集合
     */
    private List<String> allowUrls;

    @Bean
    public SystemInfo systemInfo() {
        return new SystemInfo();
    }
}
