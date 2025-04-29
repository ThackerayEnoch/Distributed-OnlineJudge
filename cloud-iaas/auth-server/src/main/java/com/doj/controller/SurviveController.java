package com.doj.controller;

import com.alibaba.fastjson2.JSONObject;
import com.doj.constant.AuthConstants;
import com.doj.model.ResultData;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author ThackerayEnoch
 * @since 2025/4/15 14:04
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class SurviveController {

    private final StringRedisTemplate stringRedisTemplate;

    @GetMapping("/survive")
    public ResultData<Boolean> survive(HttpServletRequest request) {
        ResultData<Boolean> result = new ResultData<>();
        result.setData(false);
        Cookie[] cookies = request.getCookies();
        String token = "";
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("Authorization".equals(cookie.getName())) {
                    token = cookie.getValue();
                }
            }
        }
        if (StringUtils.hasText(token)) {
            // 判断 token 值是否在 Redis 中存在
            if (Boolean.TRUE.equals(stringRedisTemplate.hasKey(AuthConstants.LOGIN_TOKEN_PREFIX + token))) {
                // 根据Token获取Redis中的用户信息(JSON)的isLoggedIn字段
                String userInfo = stringRedisTemplate.opsForValue().get(AuthConstants.LOGIN_TOKEN_PREFIX + token);
                if (StringUtils.hasText(userInfo)) {
                    // 解析JSON字符串，获取isLoggedIn字段的值
                    String isLoggedIn = userInfo.split(",")[0].split(":")[1];
                    result.setData("true".equals(isLoggedIn));
                }
            }
        }
        result.setTimestamp(System.currentTimeMillis());
        result.setMessage("Success");
        result.setStatus(10000);
        return result;
    }
}
