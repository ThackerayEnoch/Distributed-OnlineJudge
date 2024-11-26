package com.doj.strategy;

import org.springframework.security.core.userdetails.UserDetails;

/**
 * 登录策略
 * @author ThackerayEnoch
 * @since 2024/10/13 22:26
 */
public interface LoginStrategy {
    UserDetails realLogin(String username);
}
