package com.doj.factory;

import com.doj.entity.CaptchaParam;
import com.doj.strategy.CaptchaStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @description:
 * @author: ThackerayEnoch
 * @time: 2026/5/18 12:07
 */
@Component
public class CaptchaContext {

    private final List<CaptchaStrategy> strategies;

    // Spring 会自动把 NormalCaptchaStrategy 和 HustCaptchaStrategy 注入进来
    public CaptchaContext(List<CaptchaStrategy> strategies) {
        this.strategies = strategies;
    }

    /**
     * 统一对外的校验接口
     */
    public void validate(String type, CaptchaParam param) {
        // 根据 loginType 动态找到对应的策略
        CaptchaStrategy strategy = strategies.stream()
                .filter(s -> s.supports(type))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("未知的登录类型: " + type));

        // 执行具体策略
        strategy.validate(param);
    }
}
