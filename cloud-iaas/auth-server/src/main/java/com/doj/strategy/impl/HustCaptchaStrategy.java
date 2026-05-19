package com.doj.strategy.impl;

import cloud.tianai.captcha.application.ImageCaptchaApplication;
import cloud.tianai.captcha.spring.plugins.secondary.SecondaryVerificationApplication;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.file.FileReader;
import cn.hutool.core.util.StrUtil;
import com.doj.constant.AuthConstants;
import com.doj.constant.FileConstants;
import com.doj.entity.CaptchaParam;
import com.doj.service.LoginAttemptService;
import com.doj.strategy.CaptchaStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.stereotype.Component;

/**
 * Hust登录验证码校验
 *
 * @author ThackerayEnoch
 * @since 2026/5/18 12:40
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class HustCaptchaStrategy implements CaptchaStrategy {

    private final ImageCaptchaApplication application;
    private final LoginAttemptService loginAttemptService;

    @Override
    public void validate(CaptchaParam param) {
        if (ObjectUtils.isEmpty(param.getSessionId())) {
            throw new AuthenticationCredentialsNotFoundException("会话ID不能为空");
        }
        String username = loadUsernameBySessionId(param.getSessionId());
        if (ObjectUtils.isEmpty(username)) {
            return;
        }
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
        return AuthConstants.HUSTOJ_LOGIN.equals(type);
    }
    private String loadUsernameBySessionId(String sessionId){
        String sessionFile = FileConstants.HUSTOJ_SESSION_PREFIX + sessionId;
        String sessionFilePath = FileConstants.HUSTOJ_SESSION_PATH + "/" + sessionFile;
        try {
            if (!FileUtil.exist(sessionFilePath) || !FileUtil.isFile(sessionFilePath)) {
                return null;
            }
            FileReader fileReader = new FileReader(sessionFilePath);
            String sessionData = fileReader.readString();
            return parseSessionData(sessionData);
        } catch (Exception e) {
            // Log error (consider using a logging framework like SLF4J)
            log.atError().log("Failed to read session file: {}, error: {}", sessionFilePath, e.getMessage());
            throw new InternalAuthenticationServiceException("Failed to read session file", e);
        }
    }
    private String parseSessionData(String sessionStr) {
        if (sessionStr == null || sessionStr.isEmpty()) {
            return null;
        }
        String[] parts = sessionStr.split(";");
        String username = "";
        for (String part : parts) {
            if (part.startsWith("UJNOJ_user_id|s:")) {
                String valuePart = StrUtil.subAfter(part, ":", true);
                username = StrUtil.subBetween(valuePart, "\"", "\"");
                break;
            }
        }
        if (username.trim().isEmpty()) {
            return null;
        }
        return username;
    }
}
