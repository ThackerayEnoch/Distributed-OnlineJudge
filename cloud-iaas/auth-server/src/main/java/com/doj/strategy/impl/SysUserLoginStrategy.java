package com.doj.strategy.impl;

import com.doj.constant.AuthConstants;
import com.doj.strategy.LoginStrategy;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

/**
 * 系统用户登录
 * @author ThackerayEnoch
 * @since 2024/10/13 22:28
 */
@Service(AuthConstants.SYS_USER_LOGIN)
public class SysUserLoginStrategy implements LoginStrategy {
    @Override
    public UserDetails realLogin(String username) {
        return null;
    }
}
