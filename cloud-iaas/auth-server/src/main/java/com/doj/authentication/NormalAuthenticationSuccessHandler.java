package com.doj.authentication;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.doj.constant.AuthConstants;
import com.doj.constant.HttpConstants;
import com.doj.domain.LoginLog;
import com.doj.enums.impl.AuthStatusEnum;
import com.doj.mapper.LoginLogMapper;
import com.doj.model.ResultData;
import com.doj.service.UserIpLoginPolicyChecker;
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
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.InetAddress;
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
    private final UserIpLoginPolicyChecker userIpLoginPolicyChecker;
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
        // 检查 IP
        if (!checkClientIp(request, response, authentication)) {
            SecurityContextHolder.clearContext();
            return;
        }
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
                .userAgent(buildUserAgentWithIp(request))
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

    /**
     * 检查客户端IP是否被允许访问
     *
     * @param request        HTTP请求对象
     * @param response       HTTP响应对象
     * @param authentication 认证对象
     * @return true表示IP被允许，false表示IP被拒绝
     */
    private boolean checkClientIp(HttpServletRequest request, HttpServletResponse response,
                                  Authentication authentication) throws IOException {

        String clientIp = NetworkUtil.getClientIp(request);
        Object principal = authentication.getPrincipal();
        JSONObject principalJson = (JSONObject) JSON.toJSON(principal);
        Long userId = (Long) principalJson.get("uid");
        try {
            userIpLoginPolicyChecker.checkLoginPolicyByUserId(userId, clientIp);
        } catch (IllegalArgumentException e) {
            recordFailedLogin(request, authentication, "IP参数有误");
            responseIpForbidden(response, e.getMessage());
            return false;
        } catch (DisabledException e) {
            recordFailedLogin(request, authentication, e.getMessage());
            responseIpForbidden(response, e.getMessage());
            return false;
        }
        return true;
    }

    /**
     * 返回异常信息
     *
     * @author ThackerayEnoch
     * @since 2025/8/2 21:35
     **/
    private void responseIpForbidden(HttpServletResponse response, String message) throws IOException {
        response.setContentType(HttpConstants.APPLICATION_JSON);
        response.setCharacterEncoding(HttpConstants.UTF_8);
        response.setStatus(HttpStatus.BAD_REQUEST.value());
        ResultData<?> result = ResultData.forbidden(AuthStatusEnum.IP_STRATEGY_FORBIDDEN, message);
        ObjectMapper objectMapper = new ObjectMapper();
        String s = objectMapper.writeValueAsString(result);
        PrintWriter writer = response.getWriter();
        writer.write(s);
        writer.flush();
        writer.close();
    }


    /**
     * 记录失败的登录日志
     *
     * @param request        HTTP请求
     * @param authentication 认证对象
     * @param failureReason  失败原因
     */
    private void recordFailedLogin(HttpServletRequest request, Authentication authentication, String failureReason) {
        try {
            Object principal = authentication.getPrincipal();
            JSONObject principalJson = (JSONObject) JSON.toJSON(principal);

            LoginLog loginLog = LoginLog.builder()
                    .userId((Long) principalJson.get("uid"))
                    .username((String) principalJson.get("username"))
                    .ip(NetworkUtil.getClientIp(request))
                    .loginStatus(false)
                    .failureReason(failureReason)
                    .userAgent(buildUserAgentWithIp(request))
                    .loginTime(new Date())
                    .build();
            loginLogMapper.insert(loginLog);
        } catch (Exception e) {
            log.error("记录失败登录日志异常", e);
        }
    }

    private static final String[] IP_HEADERS = {
            // 1. 最标准且最常用的头部
            "X-Forwarded-For",
            "X-Real-IP",
            // 2. 传统代理和旧版 Web 服务器头部
            "Proxy-Client-IP",
            "WL-Proxy-Client-IP",
            "HTTP_CLIENT_IP",       // 通常由一些旧版 Web 服务器或代理设置
            "HTTP_X_FORWARDED_FOR", // 通常由一些旧版 Web 服务器或代理设置
            // --- 3. 新增的云厂商/CDN 头部 ---
            // 3.1. Cloudflare 专用头部：
            "CF-Connecting-IP",     // Cloudflare CDN 在开启代理模式时设置的客户端 IP
            // 3.2. 阿里云/腾讯云负载均衡可能使用的头部（需要查阅具体文档）：
            "X-Client-IP",          // 有些云服务商使用此头部
            "Ali-Cdn-Real-Ip",      // 阿里云 CDN 可能会设置
            // 3.3. 其他标准/非标准头部：
            "X-Forwarded-Host",     // 用于获取原始 Host，虽然不是 IP，但结构类似 XFF
            "X-Forwarded-Server",
            "X-Cluster-Client-IP"
    };

    private String buildUserAgentWithIp(HttpServletRequest request) {
        String ua = request.getHeader(HttpHeaders.USER_AGENT);
        if (ua == null) ua = "";

        StringBuilder sb = new StringBuilder();
        sb.append("User-Agent: ").append(ua);

        for (String header : IP_HEADERS) {
            String val = request.getHeader(header);
            if (val == null || val.isEmpty()) {
                val = "-";
            }
            sb.append(" | ").append(header).append(": ").append(val);
        }

        sb.append(" | remoteAddr: ").append(request.getRemoteAddr() == null ? "-" : request.getRemoteAddr());
        return sb.toString();
    }
}
