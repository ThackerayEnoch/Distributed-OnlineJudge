package com.doj.filter;

import com.doj.authentication.HustOJSessionAuthenticationToken;
import com.doj.constant.AuthConstants;
import com.doj.entity.CaptchaParam;
import com.doj.factory.CaptchaContext;
import com.doj.util.CookieUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;
import org.springframework.util.StringUtils;

/**
 * @author ThackerayEnoch
 * @since 2025/4/28 22:23
 */

public class LoginAuthenticationFilter extends AbstractAuthenticationProcessingFilter {

    private final CaptchaContext captchaContext;

    public LoginAuthenticationFilter(AuthenticationManager authenticationManager, CaptchaContext captchaContext) {
        super(AuthConstants.LOGIN_URL);
        this.captchaContext = captchaContext;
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
                String rawUsername = request.getParameter("username");
                String rawPassword = request.getParameter("password");
                // 格式检查
                validateUsernameAndPassword(rawUsername, rawPassword);
                String username = rawUsername.toLowerCase().trim();
                String password = rawPassword.trim();

                // 进行验证码校验（如果需要）
                CaptchaParam param = CaptchaParam.builder()
                        .username(username)
                        .captchaToken(request.getParameter(AuthConstants.CAPTCHA_TOKEN).trim())
                        .build();
                captchaContext.validate(AuthConstants.MEMBER_LOGIN, param);
                authRequest = new UsernamePasswordAuthenticationToken(username, password);
            }
            case AuthConstants.HUSTOJ_LOGIN -> {
                String rawSessionId = CookieUtil.getCookieItem(request, AuthConstants.HUSTOJ_SESSION_ID);
                // 1. Session ID 格式校验
                validateSessionId(rawSessionId);
                String sessionId = rawSessionId.trim();

                // 进行验证码校验（如果需要）
                CaptchaParam param = CaptchaParam.builder()
                        .sessionId(sessionId)
                        .captchaToken(request.getParameter(AuthConstants.CAPTCHA_TOKEN).trim())
                        .build();
                captchaContext.validate(AuthConstants.HUSTOJ_LOGIN, param);
                authRequest = new HustOJSessionAuthenticationToken(sessionId);
            }
            default -> throw new ProviderNotFoundException("不支持的登录类型: " + loginType);
        }
        return this.getAuthenticationManager().authenticate(authRequest);
    }

    /**
     * 校验用户名和密码的合法性
     */
    private void validateUsernameAndPassword(String username, String password) {
        // 1. 非空检查 (使用 org.springframework.util.StringUtils)
        if (!StringUtils.hasText(username)) {
            throw new AuthenticationServiceException("用户名不能为空!");
        }
        if (!StringUtils.hasText(password)) {
            throw new AuthenticationServiceException("密码不能为空!");
        }

        // 2. 长度检查
        String trimmedUsername = username.trim();
        String trimmedPassword = password.trim();

        if (trimmedUsername.length() < 4 || trimmedUsername.length() > 20) {
            throw new AuthenticationServiceException("用户名长度必须在 4 到 20 位之间!");
        }
        if (trimmedPassword.length() < 6 || trimmedPassword.length() > 32) {
            throw new AuthenticationServiceException("密码长度必须在 6 到 32 位之间!");
        }

        // 3. 可选：正则检查（比如限制只能输入字母数字）
        if (!trimmedUsername.matches("^[a-zA-Z0-9_]+$")) {
            throw new AuthenticationServiceException("用户名只能包含字母、数字和下划线!");
        }
    }
    /**
     * 校验 HUSTOJ Session ID 的合法性
     */
    private void validateSessionId(String sessionId) {
        // 1. 非空校验
        if (!StringUtils.hasText(sessionId)) {
            throw new AuthenticationCredentialsNotFoundException("无效会话ID,请重新登录旧OJ");
        }

        String trimmedSession = sessionId.trim();

        // 2. 长度校验
        // 传统的 PHP PHPSESSID 长度通常是 26位 或 32位（根据标准算法可能在 26-40 位之间）
        // 如果用户传了一个几百位超长字符串，直接拦截，防止 SQL 注入、内存溢出或拒绝服务攻击（DoS）
        if (trimmedSession.length() < 20 || trimmedSession.length() > 50) {
            throw new AuthenticationServiceException("无效的 HUSTOJ 会话凭证格式(长度异常)!");
        }

        // 3. 正则特征校验（可选但强烈推荐）
        // HUSTOJ 基于 PHP，其 Session ID 默认由 0-9, a-z, A-Z, 以及 "," 或 "-" 组成
        // 确保里面没有特殊攻击字符（如单引号、分号、<script>等）
        if (!trimmedSession.matches("^[a-zA-Z0-9,-]+$")) {
            throw new AuthenticationServiceException("无效的 HUSTOJ 会话凭证格式(包含非法字符)!");
        }
    }
}
