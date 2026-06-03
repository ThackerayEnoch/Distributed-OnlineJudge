package com.doj.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.doj.constant.AuthConstants;
import com.doj.pojo.dto.OnlineUserDTO;
import com.doj.pojo.vo.AdminTokenListVO;
import com.doj.pojo.vo.AdminTokenVO;
import com.doj.service.AdminTokenService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @author ThackerayEnoch
 * @since 2026/6/3 22:52
 */
@Service
@RequiredArgsConstructor
public class AdminTokenServiceImpl implements AdminTokenService {
    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public AdminTokenListVO listOnlineUsers(OnlineUserDTO dto) {
        int pageSize = dto.getOffset() == null || dto.getOffset() <= 0 ? 10 : dto.getOffset();
        int page = dto.getPage() == null || dto.getPage() <= 0 ? 1 : dto.getPage();
        int startIndex = (page - 1) * pageSize;

        Set<String> tokenKeys = stringRedisTemplate.keys(AuthConstants.LOGIN_TOKEN_PREFIX + "*");
        if (tokenKeys == null || tokenKeys.isEmpty()) {
            return AdminTokenListVO.builder()
                    .list(Collections.emptyList())
                    .total(0)
                    .build();
        }

        List<String> sortedTokenKeys = new ArrayList<>(tokenKeys);
        Collections.sort(sortedTokenKeys);
        int total = sortedTokenKeys.size();
        if (startIndex >= total) {
            return AdminTokenListVO.builder()
                    .list(Collections.emptyList())
                    .total(total)
                    .build();
        }

        int endIndex = Math.min(startIndex + pageSize, total);
        List<AdminTokenVO> pageList = new ArrayList<>();
        for (String tokenKey : sortedTokenKeys.subList(startIndex, endIndex)) {
            String userJsonStr = stringRedisTemplate.opsForValue().get(tokenKey);
            if (!StringUtils.hasText(userJsonStr)) {
                continue;
            }

            JSONObject json = JSONObject.parseObject(userJsonStr);
            Long uid = json.getLong("uid");
            Integer roleId = json.getInteger("roleId");
            String username = json.getString("username");
            String nickname = json.getString("nickname");
            String ip = json.getString("ip");
            String loginTime = json.getString("loginTime");

            long ttlSeconds = stringRedisTemplate.getExpire(tokenKey, TimeUnit.SECONDS);
            if (ttlSeconds <= 0) {
                continue;
            }

            pageList.add(AdminTokenVO.builder()
                    .uid(uid)
                    .username(username)
                    .nickname(nickname)
                    .roleId(roleId)
                    .loginTime(loginTime)
                    .loingIp(ip)
                    .tokenTtlSeconds(Math.toIntExact(ttlSeconds))
                    .build());
        }

        return AdminTokenListVO.builder()
                .list(pageList)
                .total(total)
                .build();
    }

    @Override
    public String kickOutOnlineUser(Long uid) {
        String userKey = AuthConstants.LOGIN_USER_PREFIX + uid;
        String token = stringRedisTemplate.opsForValue().get(userKey);
        if (StringUtils.hasText(token)) {
            stringRedisTemplate.delete(AuthConstants.LOGIN_TOKEN_PREFIX + token);
        }
        stringRedisTemplate.delete(userKey);
        return "踢出成功";
    }
}
