package com.doj.service.impl;

import com.doj.service.LoginAttemptService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 验证码登录尝试服务实现类
 *
 * @author ThackerayEnoch
 * @since 2026/5/17 23:13
 */
@Service
@RequiredArgsConstructor
public class LoginAttemptServiceImpl implements LoginAttemptService {

    private final StringRedisTemplate redisTemplate;

    private static final String FAIL_COUNT_PREFIX = "login_fail_count:";
    private static final int MAX_ATTEMPTS_WITHOUT_CAPTCHA = 2; // 超过这个次数就需要验证码
    private static final String IP_MINUTE_SPEED_PREFIX = "ip_login_speed:";
    private static final int MAX_REQUESTS_PER_MINUTE = 10;
    private static final Set<String> STATIC_IP_BLACKLIST = Set.of(
            "127.0.0.1",
            "0:0:0:0:0:0:0:1" // IPv6 的本地环回地址
    );
    private static final Set<String> STATIC_IP_WHITELIST = Set.of(
            "172.16.226.97" // 学校WebVPN 代理服务器地址
    );
    // 判断是否需要验证码
    public boolean isCaptchaRequired(String username) {
        String countStr = redisTemplate.opsForValue().get(FAIL_COUNT_PREFIX + username);
        if (countStr == null) return false;
        int count = Integer.parseInt(countStr);
        return count >= MAX_ATTEMPTS_WITHOUT_CAPTCHA;
    }

    // 登录失败增加计数
    public void increaseFailCount(String username) {
        String key = FAIL_COUNT_PREFIX + username;
        redisTemplate.opsForValue().increment(key);
        redisTemplate.expire(key, 30, TimeUnit.MINUTES); // 30分钟后重置
    }

    // 登录成功清除计数
    public void clearFailCount(String username) {
        redisTemplate.delete(FAIL_COUNT_PREFIX + username);
    }

    @Override
    public boolean isIpBlockedFromLogin(String ip) {
        if (ip == null || ip.isBlank()) {
            return false;
        }
        // 黑名单直接拒绝
        if (STATIC_IP_BLACKLIST.contains(ip.trim())) {
            return true;
        }
        // 白名单放行
        if (STATIC_IP_WHITELIST.contains(ip.trim())) {
            return false;
        }
        // 检查一分钟内的登录请求总次数（防止高频爆破）
        String speedKey = IP_MINUTE_SPEED_PREFIX + ip;
        String currentCountStr = redisTemplate.opsForValue().get(speedKey);
        if (currentCountStr != null && Integer.parseInt(currentCountStr) >= MAX_REQUESTS_PER_MINUTE) {
            // 超过一分钟 10 次，直接熔断拒绝
            return true;
        }
        // 关键点：只要他没被封，本次请求进来了，就立刻让计数器加 1
        Long increment = redisTemplate.opsForValue().increment(speedKey);
        if (increment != null && increment == 1) {
            // 如果是这一分钟内的第一次请求，设置 60 秒的过期时间，到期自动重置
            redisTemplate.expire(speedKey, 60, TimeUnit.SECONDS);
        }
        return false;
    }
}
