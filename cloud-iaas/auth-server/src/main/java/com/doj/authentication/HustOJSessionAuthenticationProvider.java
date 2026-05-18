package com.doj.authentication;

import com.doj.model.SecurityUser;
import com.doj.service.LoginIpService;
import com.doj.service.UserIpLoginPolicyChecker;
import com.doj.strategy.LegacySessionStrategy;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/4/28 22:12
 */
@Configuration
@RequiredArgsConstructor
public class HustOJSessionAuthenticationProvider implements AuthenticationProvider {
    private final LegacySessionStrategy legacySessionStrategy;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        if (!(authentication instanceof HustOJSessionAuthenticationToken token)) {
            throw new InternalAuthenticationServiceException("不支持的Token类型");
        }
        String sessionId = token.getHustOJSessionId();
        if (ObjectUtils.isEmpty(sessionId)) {
            throw new AuthenticationCredentialsNotFoundException("会话ID不能为空");
        }
        SecurityUser user = legacySessionStrategy.loadUserByLegacySession(sessionId);
        if (user == null) {
            throw new AuthenticationCredentialsNotFoundException("无效会话ID,请重新登录");
        }
        // 进行账户状态校验
        AccountStatusUserDetailsChecker checker = new AccountStatusUserDetailsChecker();
        checker.check(user);
        return new HustOJSessionAuthenticationToken(user, user.getAuthorities());
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return HustOJSessionAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
