package com.doj.authentication;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.doj.constant.AuthConstants;
import com.doj.constant.HttpConstants;
import com.doj.domain.LoginLog;
import com.doj.enums.impl.AuthStatusEnum;
import com.doj.mapper.LoginLogMapper;
import com.doj.model.ResultData;
import com.doj.service.LoginAttemptService;
import com.doj.service.LoginIpService;
import com.doj.service.TokenService;
import com.doj.service.UserIpLoginPolicyChecker;
import com.doj.util.NetworkUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Date;
import java.util.TimeZone;
import java.util.UUID;

/**
 * @author ThackerayEnoch
 * @since 2025/4/28 22:46
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class NormalAuthenticationSuccessHandler implements AuthenticationSuccessHandler {
    private final LoginAttemptService loginAttemptService;
    private final LoginIpService loginIpService;
    private final TokenService tokenService;
    private final LoginLogMapper loginLogMapper;

    /**
     * 登录成功处理器
     */
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        response.setContentType(HttpConstants.APPLICATION_JSON);
        response.setCharacterEncoding(HttpConstants.UTF_8);
        // 检查 IP
        if (!loginIpService.checkClientIp(request, response, authentication)) {
            SecurityContextHolder.clearContext();
            return;
        }
        // 生成 Token
        String token = UUID.randomUUID().toString();
        Object principal = authentication.getPrincipal();
        JSONObject principalJson = (JSONObject) JSON.toJSON(principal);
        principalJson.remove("authorities");
        principalJson.remove("password");
        principalJson.put("ip", NetworkUtil.getClientIp(request));
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        sdf.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"));
        principalJson.put("loginTime",sdf.format(new Date()));
        String userJsonStr = principalJson.toJSONString();
        // 写入Redis
        tokenService.addTokenForSingleLogin((Long) principalJson.get("uid"), token, userJsonStr);
        // 清除登录尝试计数
        loginAttemptService.clearFailCount((String) principalJson.get("username"));
        // 写入日志 可抽离进行异步记录加快登录速度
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
