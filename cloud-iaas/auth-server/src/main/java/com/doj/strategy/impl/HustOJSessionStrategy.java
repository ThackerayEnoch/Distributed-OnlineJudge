package com.doj.strategy.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.file.FileReader;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doj.constant.AuthConstants;
import com.doj.constant.FileConstants;
import com.doj.domain.LoginAuthUser;
import com.doj.mapper.LoginAuthUserMapper;
import com.doj.model.SecurityUser;
import com.doj.service.UserConvertService;
import com.doj.strategy.LegacySessionStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.HashSet;
import java.util.Set;

/**
 * HustOJ登录策略
 *
 * @author ThackerayEnoch
 * @since 2025/4/28 22:17
 */
@Slf4j
@Service(AuthConstants.HUSTOJ_LOGIN)
@RequiredArgsConstructor
public class HustOJSessionStrategy implements LegacySessionStrategy {

    private final LoginAuthUserMapper loginMemberUserMapper;

    private final UserConvertService userConvertService;

    /**
     * 实现
     *
     * @param legacySessionId HustOJ的sessionId
     * @return SecurityUser:登录成功, null:登录失败
     * @author ThackerayEnoch
     * @since 2025/4/28 22:18
     **/
    @Override
    public SecurityUser loadUserByLegacySession(String legacySessionId) {
        String sessionId = FileConstants.HUSTOJ_SESSION_PREFIX + legacySessionId;
        String sessionFilePath = FileConstants.HUSTOJ_SESSION_PATH + "/" + sessionId;
        try {
            if (!FileUtil.exist(sessionFilePath) || !FileUtil.isFile(sessionFilePath)) {
                return null;
            }
            FileReader fileReader = new FileReader(sessionFilePath);
            String sessionData = fileReader.readString();
            return parseSessionData(sessionData);
        } catch (Exception e) {
            // Log error (consider using a logging framework like SLF4J)
            log.atError().log("Failed to read session file: {}, error: {}", sessionFilePath, e.getMessage());
            throw new AuthenticationCredentialsNotFoundException("Failed to read session file", e);
        }
    }

    private SecurityUser parseSessionData(String sessionStr) {
        if (sessionStr == null || sessionStr.isEmpty()) {
            return null;
        }
        String[] parts = sessionStr.split(";");
        String username = "";
        for (String part : parts) {
            if (part.startsWith("UJNOJ_user_id|s:")) {
                String valuePart = StrUtil.subAfter(part, ":", true);
                username = StrUtil.subBetween(valuePart, "\"", "\"");
                break;
            }
        }
        if (username.trim().isEmpty()) {
            return null;
        }
        return getUserInfo(username);
    }

    private SecurityUser getUserInfo(String username) {
        LoginAuthUser user = loginMemberUserMapper.selectOne(new LambdaQueryWrapper<LoginAuthUser>()
                .eq(LoginAuthUser::getUsername, StrUtil.cleanBlank(username.toLowerCase()))
        );
        if (ObjectUtil.isNotNull(user)) {
            Set<String> perms = loginMemberUserMapper.selectPermsByUserId(user.getId());
            Long roleId = loginMemberUserMapper.selectRoleIdByUserId(user.getId());
            SecurityUser securityUser = SecurityUser.builder()
                    .uid(user.getId())
                    .nickname(user.getNickname())
                    .username(user.getUsername())
                    .password(user.getPassword())
                    .roleId(roleId)
                    .isLoggedIn(user.getIsLoggedIn())
                    .email(user.getEmail())
                    .status(user.getStatus())
                    .expireTime(user.getExpireTime())
                    .build();
            if (ObjectUtils.isEmpty(perms)) {
                securityUser.setPerms(new HashSet<>());
            } else {
                securityUser.setPerms(perms);
            }
            return securityUser;
        } else {
            SecurityUser user1 = userConvertService.convertUserFromOldOJ(username);
            if (user1 != null) {
                return user1;
            }
        }
        throw new UsernameNotFoundException("用户 " + username + " 不存在");
    }
}
