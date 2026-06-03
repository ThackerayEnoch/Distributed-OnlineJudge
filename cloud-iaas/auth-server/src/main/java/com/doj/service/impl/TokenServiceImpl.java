package com.doj.service.impl;

import com.doj.constant.AuthConstants;
import com.doj.service.TokenService;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import java.util.Arrays;

/**
 * 实现禁止多登录的Token管理器
 * @author ThackerayEnoch
 * @since 2026/6/3 22:04
 */
@Service
@RequiredArgsConstructor
public class TokenServiceImpl implements TokenService {
    private final StringRedisTemplate stringRedisTemplate;

    private static final DefaultRedisScript<Long> UPSERT_SINGLE_LOGIN_SCRIPT = new DefaultRedisScript<>(
            "local existing = redis.call('GET', KEYS[1]);" +
                    "if existing then redis.call('DEL', ARGV[4] .. existing); end;" +
                    "redis.call('SET', KEYS[2], ARGV[2], 'EX', ARGV[3]);" +
                    "redis.call('SET', KEYS[1], ARGV[1], 'EX', ARGV[3]);" +
                    "return 1;",
            Long.class
    );

    @Override
    public void addTokenForSingleLogin(Long uid, String token, String userJsonStr) {
        if (uid == null || token == null || token.isEmpty() || userJsonStr == null) {
            return;
        }

        String userKey = AuthConstants.LOGIN_USER_PREFIX + uid;
        String tokenKey = AuthConstants.LOGIN_TOKEN_PREFIX + token;
        long ttlSeconds = AuthConstants.TOKEN_TIME;

        stringRedisTemplate.execute(
                UPSERT_SINGLE_LOGIN_SCRIPT,
                Arrays.asList(userKey, tokenKey),
                token,
                userJsonStr,
                String.valueOf(ttlSeconds),
                AuthConstants.LOGIN_TOKEN_PREFIX
        );
    }

    @Override
    public void deleteToken(String token) {
        if (token == null || token.isEmpty()) {
            return;
        }
        String tokenKey = AuthConstants.LOGIN_TOKEN_PREFIX + token;
        String userJsonStr = stringRedisTemplate.opsForValue().get(tokenKey);
        if (userJsonStr != null && !userJsonStr.isEmpty()) {
            try {
                JSONObject principalJson = JSON.parseObject(userJsonStr);
                Long uid = principalJson.getLong("uid");
                if (uid != null) {
                    stringRedisTemplate.delete(AuthConstants.LOGIN_USER_PREFIX + uid);
                }
            } catch (Exception e) {
                // Ignore parse failures and still remove token key.
            }
        }
        stringRedisTemplate.delete(tokenKey);
    }

}
