package com.doj.strategy.impl;

import cloud.tianai.captcha.application.ImageCaptchaApplication;
import cloud.tianai.captcha.spring.plugins.secondary.SecondaryVerificationApplication;
import com.doj.constant.AuthConstants;
import com.doj.entity.CaptchaParam;
import com.doj.service.LoginAttemptService;
import com.doj.service.impl.LoginAttemptServiceImpl;
import com.doj.strategy.CaptchaStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.stereotype.Component;

/**
 * 常规登录验证码校验
 *
 * @author ThackerayEnoch
 * @since 2026/5/18 12:40
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NormalCaptchaStrategy implements CaptchaStrategy {

    private final ImageCaptchaApplication application;
    private final LoginAttemptService loginAttemptService;

    @Override
    public void validate(CaptchaParam param) {
        if (ObjectUtils.isEmpty(param.getUsername())) {
            throw new BadCredentialsException("用户名不能为空");
        }
        param.setUsername(param.getUsername().trim());
        // 1. 检查是否达到需要验证码的阈值
        if (!loginAttemptService.isCaptchaRequired(param.getUsername())) {
            return; // 失败次数少于2次，直接放行
        }

        if (ObjectUtils.isEmpty(param.getCaptchaToken())) {
            throw new InsufficientAuthenticationException("验证码Token不能为空");
        }
        boolean valid = ((SecondaryVerificationApplication) application).secondaryVerification(param.getCaptchaToken().trim());
        if (!valid) {
            throw new InsufficientAuthenticationException("验证码错误或已过期");
        }
    }

    @Override
    public boolean supports(String type) {
        return AuthConstants.MEMBER_LOGIN.equals(type);
    }
}
