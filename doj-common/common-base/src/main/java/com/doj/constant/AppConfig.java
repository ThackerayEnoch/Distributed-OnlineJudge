package com.doj.constant;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/7/26 22:13
 */
@Data
@Component
@ConfigurationProperties(prefix = "app.constants")
public class AppConfig {
    private int maxSearchLength;
}
