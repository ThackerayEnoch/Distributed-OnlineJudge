package com.doj.strategy.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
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
import org.springframework.util.ObjectUtils;

import java.util.HashSet;
import java.util.Set;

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
                .eq(LoginAuthUser::getUsername, StrUtil.cleanBlank(username.toLowerCase()))
        );
        if (ObjectUtil.isNotNull(user)) {
            Set<String> perms = loginMemberUserMapper.selectPermsByUserId(user.getId());
            Long roleId = loginMemberUserMapper.selectRoleIdByUserId(user.getId());
            SecurityUser securityUser = SecurityUser.builder()
                    .uid(user.getId())
                    .nickname(user.getNickname())
                    .username(user.getUsername().trim())
                    .password(user.getPassword().trim())
                    .roleId(roleId)
                    .isLoggedIn(user.getIsLoggedIn())
                    .email(user.getEmail())
                    .status(user.getStatus())
                    .expireTime(user.getExpireTime())
                    .build();
            if(ObjectUtils.isEmpty(perms)){
                securityUser.setPerms(new HashSet<>());
            }else{
                securityUser.setPerms(perms);
            }
            return securityUser;
        }
        throw new UsernameNotFoundException("User " + username + " does not exist");
    }
}
