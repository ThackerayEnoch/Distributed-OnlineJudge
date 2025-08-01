package com.doj.constant;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 配置文件类
 *
 * @author ThackerayEnoch
 * @since 2025/7/26 21:59
 */
@Component
@RequiredArgsConstructor
public class AppConstants {
    private static AppConfig appConfig;
    private final AppConfig config;

    @PostConstruct
    public void init() {
        AppConstants.appConfig = this.config;
    }

    public static int getMaxSearchLength() {
        return appConfig.getMaxSearchLength();
    }
}
