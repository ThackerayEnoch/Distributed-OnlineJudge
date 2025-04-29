package com.doj.authentication;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

/**
 * @author ThackerayEnoch
 * @since 2025/4/28 22:06
 */
@Slf4j
@Getter
public class HustOJSessionAuthenticationToken extends AbstractAuthenticationToken {

    private final String hustOJSessionId;
    private final Object principal;

    public HustOJSessionAuthenticationToken(String legacySessionId) {
        super(null);
        this.hustOJSessionId = legacySessionId;
        this.principal = null;
        setAuthenticated(false);
    }

    public HustOJSessionAuthenticationToken(Object principal, Collection<? extends GrantedAuthority> authorities) {
        super(authorities);
        this.hustOJSessionId = null;
        this.principal = principal;
        setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return null;
    }

    @Override
    public Object getPrincipal() {
        return this.principal;
    }
}
