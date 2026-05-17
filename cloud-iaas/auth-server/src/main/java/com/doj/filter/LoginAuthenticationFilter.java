package com.doj.filter;

import com.doj.authentication.HustOJSessionAuthenticationToken;
import com.doj.constant.AuthConstants;
import com.doj.service.LoginAttemptService;
import com.doj.util.CookieUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;

import java.io.IOException;

/**
 * @author ThackerayEnoch
 * @since 2025/4/28 22:23
 */

public class LoginAuthenticationFilter extends AbstractAuthenticationProcessingFilter {


    private final LoginAttemptService loginAttemptService;

    public LoginAuthenticationFilter(AuthenticationManager authenticationManager, LoginAttemptService loginAttemptService) {
        super(AuthConstants.LOGIN_URL);
        this.loginAttemptService = loginAttemptService;
        setAuthenticationManager(authenticationManager);
    }

    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
            throws AuthenticationException {
        String loginType = request.getHeader(AuthConstants.LOGIN_TYPE);
        if (loginType == null) {
            throw new ProviderNotFoundException("登录类型缺失!");
        }
        Authentication authRequest;
        switch (loginType) {
            case AuthConstants.MEMBER_LOGIN -> {
                String username = request.getParameter("username").toLowerCase().trim();
                String password = request.getParameter("password").trim();
                // 进行验证码校验（如果需要）
                this.validateCaptchaIfRequired(request, username);
                authRequest = new UsernamePasswordAuthenticationToken(username, password);
            }
            case AuthConstants.HUSTOJ_LOGIN -> {
                String sessionId = CookieUtil.getCookieItem(request, AuthConstants.HUSTOJ_SESSION_ID);
                authRequest = new HustOJSessionAuthenticationToken(sessionId);
            }
            default -> throw new ProviderNotFoundException("不支持的登录类型: " + loginType);
        }
        return this.getAuthenticationManager().authenticate(authRequest);
    }

    private void validateCaptchaIfRequired(HttpServletRequest request, String username) {

        if (ObjectUtils.isEmpty(username)) {
            throw new BadCredentialsException("用户名不能为空");
        }

        // 1. 检查是否达到需要验证码的阈值
        if (!loginAttemptService.isCaptchaRequired(username)) {
            return; // 失败次数少于2次，直接放行
        }

        // 2. 提取用户输入的验证码和服务器保存的验证码
        String captchaReceived = CookieUtil.getCookieItem(request, AuthConstants.CAPTCHA_KEY);

        if (ObjectUtils.isEmpty(captchaReceived)) {
            throw new BadCredentialsException("验证码不能为空");
        }

        String captchaExpected = loginAttemptService.getCaptchaKey(username);

        // 3. 无论校验成功或失败，先销毁当前的验证码，防止被爆破工具复用
        if (captchaExpected != null) {
            loginAttemptService.removeCaptchaKey(username);
        }

        // 4. 执行比对
        if (ObjectUtils.isEmpty(captchaReceived) || !captchaReceived.equalsIgnoreCase(captchaExpected)) {
            // 抛出 Spring Security 标准的认证异常
            throw new InsufficientAuthenticationException("验证码错误或已过期");
        }
    }
}
