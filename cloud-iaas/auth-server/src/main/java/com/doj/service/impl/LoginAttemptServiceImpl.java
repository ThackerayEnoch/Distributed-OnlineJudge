package com.doj.service.impl;

import com.doj.service.CaptchaService;
import com.doj.service.LoginAttemptService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 验证码登录尝试服务实现类
 * @author ThackerayEnoch
 * @since 2026/5/17 23:13
 */
@Service
@RequiredArgsConstructor
public class LoginAttemptServiceImpl implements LoginAttemptService {

    private final StringRedisTemplate redisTemplate;
    private final CaptchaService captchaService;

    private static final String FAIL_COUNT_PREFIX = "login_fail_count:";
    private static final String LOGIN_CAPTCHA_PREFIX = "login_captcha:";
    private static final int MAX_ATTEMPTS_WITHOUT_CAPTCHA = 2; // 超过这个次数就需要验证码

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
    public String getCaptchaKey(String username) {
        String captchaKey = LOGIN_CAPTCHA_PREFIX + username;
        // 1. 先检查 Redis 中是否已经存在该用户的验证码 Key
        String existingValue = redisTemplate.opsForValue().get(captchaKey);
        if (existingValue != null) {
            // 如果已经存在，直接返回旧的 Key（避免重复生成导致前端图片频繁刷新或前一次的验证码失效）
            return existingValue;
        }
        // 2. 如果不存在，再创建新的验证码逻辑
        // 提示：这里生成的 newCaptchaKey 通常作为存验证码真实答案的 Redis Key，或者直接就是验证码的临时标识
        String newCaptchaValue = captchaService.generateCaptchaKey();
        // 3. 存入 Redis，设置 5 分钟过期时间
        redisTemplate.opsForValue().set(captchaKey, newCaptchaValue, 5, TimeUnit.MINUTES);
        return newCaptchaValue;
    }

    @Override
    public void removeCaptchaKey(String username) {
        redisTemplate.delete(LOGIN_CAPTCHA_PREFIX + username);
    }
}
