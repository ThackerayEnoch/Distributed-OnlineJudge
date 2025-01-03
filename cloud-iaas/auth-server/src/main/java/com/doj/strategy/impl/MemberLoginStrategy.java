package com.doj.strategy.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doj.constant.AuthConstants;
import com.doj.domain.LoginAuthUser;
import com.doj.mapper.LoginAuthUserMapper;
import com.doj.model.SecurityUser;
import com.doj.strategy.LoginStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashSet;

/**
 * 普通用户登录
 *
 * @author ThackerayEnoch
 * @since 2024/10/13 22:29
 */
@Slf4j
@Service(AuthConstants.MEMBER_LOGIN)
@RequiredArgsConstructor
public class MemberLoginStrategy implements LoginStrategy {

    private final LoginAuthUserMapper loginMemberUserMapper;

    @Override
    public UserDetails realLogin(String username) {
        LoginAuthUser user = loginMemberUserMapper.selectOne(new LambdaQueryWrapper<LoginAuthUser>()
                .eq(LoginAuthUser::getUsername, username.toLowerCase())
        );
        if (ObjectUtil.isNotNull(user)) {
//            Set<String> perms = loginMemberUserMapper.selectPermsById(user.getUId());

            SecurityUser securityUser = new SecurityUser();
            securityUser.setUid(user.getUId());
            securityUser.setUsername(AuthConstants.MEMBER_LOGIN + user.getUsername());
            securityUser.setPassword(user.getPassword());
            securityUser.setEmail(user.getEmail());
            securityUser.setStatus(user.getStatus());
//            if (CollectionUtil.isNotEmpty(perms) && !perms.isEmpty()) {
//                securityUser.setPerms(perms);
//            }
            securityUser.setPerms(new HashSet<>());
            return securityUser;
        }
        throw new UsernameNotFoundException("User " + username + " does not exist");
    }
}
