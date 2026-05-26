package com.doj.filter;

import com.doj.constant.AuthConstants;
import com.doj.constant.HttpConstants;
import com.doj.enums.impl.AuthStatusEnum;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.model.ResultData;
import com.doj.service.LoginAttemptService;
import com.doj.util.NetworkUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.io.PrintWriter;

/**
 * IP登录速率限制过滤器，对登录请求IP地址进行速率限制。
 *
 * @author ThackerayEnoch
 * @since 2026/5/18 21:24
 */
@Component
@RequiredArgsConstructor
public class IpLoginRateLimitFilter extends OncePerRequestFilter {
    private final LoginAttemptService loginAttemptService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // 只拦截登录请求（根据你的实际登录接口调整路径）
        if ("/api/a/doLogin".equals(request.getRequestURI()) && "POST".equalsIgnoreCase(request.getMethod())) {
            String ip = NetworkUtil.getClientIp(request);

            // 判断该 IP 是否已经超限需要被封禁/阻断
            if (loginAttemptService.isIpBlockedFromLogin(ip)) {

                // 触发熔断
                response.setContentType(HttpConstants.APPLICATION_JSON);
                response.setCharacterEncoding(HttpConstants.UTF_8);
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                ResultData<?> result = ResultData.badRequest(CommonStatusEnum.TOO_MANY_REQUESTS,"登录过于频繁，请一分钟后再试");
                // 返回
                ObjectMapper objectMapper = new ObjectMapper();
                String s = objectMapper.writeValueAsString(result);
                PrintWriter writer = response.getWriter();
                writer.write(s);
                writer.flush();
                writer.close();
                return;
            }
        }

        // 没有超限或者是普通请求，继续往后走
        filterChain.doFilter(request, response);
    }
}
