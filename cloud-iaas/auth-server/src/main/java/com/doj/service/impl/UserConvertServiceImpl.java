package com.doj.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doj.domain.UserInfo;
import com.doj.domain.Users;
import com.doj.mapper.LoginAuthUserMapper;
import com.doj.mapper.UserInfoMapper;
import com.doj.model.SecurityUser;
import com.doj.secondaryMapper.UsersMapper;
import com.doj.service.UserConvertService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.HashSet;

@Service
@RequiredArgsConstructor
public class UserConvertServiceImpl implements UserConvertService {
    private final UsersMapper usersMapper;
    private final UserInfoMapper userInfoMapper;

    @Override
    public SecurityUser convertUserFromOldOJ(String username) {
        Users user = usersMapper.selectOne(new LambdaQueryWrapper<Users>()
                .eq(Users::getUserId, username));
        if (user != null) {
            // 插入到新数据库
            UserInfo userInfo = UserInfo.builder()
                    .username(username)
                    .password("{md5}" + user.getPassword())
                    .nickname(user.getNick())
                    .school("济南大学")
                    .number(username)
                    .email(user.getEmail())
                    .isLoggedIn(false)
                    .status(false)
                    .createTime(new Date())
                    .updateTime(new Date())
                    .build();
            ZoneId zoneId = ZoneId.systemDefault();
            if (ObjectUtils.isNotEmpty(user.getRegTime())) {
                Date expireTime = Date.from(user.getRegTime().toInstant()
                        .atZone(zoneId)
                        .plusYears(4)
                        .toInstant());
                userInfo.setExpireTime(expireTime);
            } else {
                Date expireTime = Date.from(ZonedDateTime.now(zoneId)
                        .plusYears(4)
                        .toInstant());
                userInfo.setExpireTime(expireTime);
            }
            int result = userInfoMapper.insert(userInfo);
            if (result != 1) {
                return null;
            }
            return SecurityUser.builder()
                    .uid(Long.valueOf(userInfo.getId()))
                    .nickname(userInfo.getNickname())
                    .username(userInfo.getUsername())
                    .password(userInfo.getPassword())
                    .isLoggedIn(false)
                    .email(user.getEmail())
                    .status(userInfo.getStatus() ? 1 : 0)
                    .perms(new HashSet<>())
                    .build();
        }
        return null;
    }
}
