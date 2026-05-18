package com.doj.strategy;

import com.doj.entity.CaptchaParam;

/**
 * @author ThackerayEnoch
 * @since 2026/5/18 12:37
 */
public interface CaptchaStrategy {
    /**
     * 执行校验，如果校验失败则抛出自定义异常
     */
    void validate(CaptchaParam param);
    boolean supports(String type);
}
