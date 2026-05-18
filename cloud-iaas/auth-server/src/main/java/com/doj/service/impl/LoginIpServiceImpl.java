package com.doj.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.doj.constant.HttpConstants;
import com.doj.domain.LoginLog;
import com.doj.enums.impl.AuthStatusEnum;
import com.doj.mapper.LoginLogMapper;
import com.doj.model.ResultData;
import com.doj.service.LoginIpService;
import com.doj.service.UserIpLoginPolicyChecker;
import com.doj.util.NetworkUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Date;

/**
 * @description:
 * @author: ThackerayEnoch
 * @time: 2026/5/18 20:32
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LoginIpServiceImpl implements LoginIpService {
    private final UserIpLoginPolicyChecker userIpLoginPolicyChecker;
    private final LoginLogMapper loginLogMapper;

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

    /**
     * 检查客户端IP是否被允许访问
     *
     * @param request        HTTP请求对象
     * @param response       HTTP响应对象
     * @param authentication 认证对象
     * @return true表示IP被允许，false表示IP被拒绝
     */
    public boolean checkClientIp(HttpServletRequest request, HttpServletResponse response,
                                 Authentication authentication) {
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
    private void responseIpForbidden(HttpServletResponse response, String message) {
        response.setContentType(HttpConstants.APPLICATION_JSON);
        response.setCharacterEncoding(HttpConstants.UTF_8);
        response.setStatus(HttpStatus.BAD_REQUEST.value());
        ResultData<?> result = ResultData.forbidden(AuthStatusEnum.IP_STRATEGY_FORBIDDEN, message);
        try (PrintWriter writer = response.getWriter()) {
            ObjectMapper objectMapper = new ObjectMapper();
            String s = objectMapper.writeValueAsString(result);
            writer.write(s);
            writer.flush();
        }catch (IOException e){
            log.error("返回IP登录失败异常", e);
        }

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

    public String buildUserAgentWithIp(HttpServletRequest request) {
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
