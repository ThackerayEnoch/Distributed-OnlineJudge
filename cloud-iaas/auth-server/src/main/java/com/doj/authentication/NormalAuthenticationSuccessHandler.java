package com.doj.authentication;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.doj.constant.AuthConstants;
import com.doj.constant.HttpConstants;
import com.doj.domain.LoginLog;
import com.doj.mapper.LoginLogMapper;
import com.doj.model.ResultData;
import com.doj.util.NetworkUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.Duration;
import java.util.Date;
import java.util.UUID;

/**
 * @author ThackerayEnoch
 * @since 2025/4/28 22:46
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class NormalAuthenticationSuccessHandler implements AuthenticationSuccessHandler {
    private final StringRedisTemplate stringRedisTemplate;
    private final LoginLogMapper loginLogMapper;

    /**
     * 登录成功处理器
     */
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        response.setContentType(HttpConstants.APPLICATION_JSON);
        response.setCharacterEncoding(HttpConstants.UTF_8);
        // 生成 Token
        String token = UUID.randomUUID().toString();
        Object principal = authentication.getPrincipal();
        JSONObject principalJson = (JSONObject) JSON.toJSON(principal);
        principalJson.remove("authorities");
        principalJson.remove("password");
        String userJsonStr = principalJson.toJSONString();
        stringRedisTemplate.opsForValue().set(AuthConstants.LOGIN_TOKEN_PREFIX + token, userJsonStr, Duration.ofSeconds(AuthConstants.TOKEN_TIME));
        // 写入日志
        LoginLog loginLog = LoginLog.builder()
                .userId((Long) principalJson.get("uid"))
                .username((String) principalJson.get("username"))
                .ip(NetworkUtil.getClientIp(request))
                .loginStatus(true)
                .failureReason(null)
                .userAgent(request.getHeader(HttpHeaders.USER_AGENT))
                .loginTime(new Date())
                .build();
        loginLogMapper.insert(loginLog);
        // 设置 HTTP Only Cookie
        Cookie tokenCookie = new Cookie(AuthConstants.AUTHORIZATION, token);
        tokenCookie.setHttpOnly(true);
        tokenCookie.setSecure(false);
        tokenCookie.setPath("/");
        tokenCookie.setMaxAge(Math.toIntExact(Integer.MAX_VALUE));
        response.addCookie(tokenCookie);
        // 返回 Token
        JSONObject json = new JSONObject();
        json.put("roleId", principalJson.get("roleId"));
        json.put("username", principalJson.get("username"));
        json.put("nickname", principalJson.get("nickname"));
        json.put("userId", principalJson.get("uid"));
        json.put("isLoggedIn", principalJson.get("isLoggedIn"));
        ResultData<?> result = ResultData.ok(json);

        ObjectMapper objectMapper = new ObjectMapper();
        String s = objectMapper.writeValueAsString(result);
        PrintWriter writer = response.getWriter();
        writer.write(s);
        writer.flush();
        writer.close();
    }
}
