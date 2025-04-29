package com.doj.filter;

import com.doj.authentication.HustOJSessionAuthenticationToken;
import com.doj.authentication.NormalAuthenticationFailureHandler;
import com.doj.authentication.NormalAuthenticationSuccessHandler;
import com.doj.constant.AuthConstants;
import com.doj.util.CookieUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderNotFoundException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;

import java.io.IOException;

/**
 * @author ThackerayEnoch
 * @since 2025/4/28 22:23
 */

public class LoginAuthenticationFilter extends AbstractAuthenticationProcessingFilter {
    public LoginAuthenticationFilter(AuthenticationManager authenticationManager) {
        super(AuthConstants.LOGIN_URL);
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
                String username = request.getParameter("username");
                String password = request.getParameter("password");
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
}
