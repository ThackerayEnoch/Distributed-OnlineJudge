package com.doj.authentication;

import com.doj.constant.HttpConstants;
import com.doj.domain.LoginLog;
import com.doj.enums.impl.AuthStatusEnum;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.exception.AuthExceptionHandler;
import com.doj.mapper.LoginLogMapper;
import com.doj.model.ResultData;
import com.doj.service.LoginAttemptService;
import com.doj.util.NetworkUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Date;
import java.util.stream.Collectors;

/**
 * @author ThackerayEnoch
 * @since 2025/4/28 22:50
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class NormalAuthenticationFailureHandler implements AuthenticationFailureHandler {

    private final LoginLogMapper loginLogMapper;

    private final LoginAttemptService loginAttemptService;

    /**
     * 登录失败处理器
     */
    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws IOException {
        response.setContentType(HttpConstants.APPLICATION_JSON);
        response.setCharacterEncoding(HttpConstants.UTF_8);
        response.setStatus(HttpStatus.BAD_REQUEST.value());
        // 处理异常
        ResultData<?> result = AuthExceptionHandler.handleAuthenticationException(exception);
        // 写入日志
        // 尝试解析用户名
        String username = "";
        try {
            // 处理表单格式请求
            if (request.getContentType() != null &&
                    request.getContentType().contains(MediaType.APPLICATION_FORM_URLENCODED_VALUE)) {
                username = request.getParameter("username");
            }
            // 处理JSON格式请求
            else if (request.getContentType() != null &&
                    request.getContentType().contains(MediaType.APPLICATION_JSON_VALUE)) {
                String requestBody = request.getReader().lines().collect(Collectors.joining());
                JsonNode jsonNode = new ObjectMapper().readTree(requestBody);
                username = jsonNode.path("username").asText();
            }
        } catch (IOException e) {
            log.error("解析用户名失败", e);
        }
        // 记录失败次数
        if (ObjectUtils.isNotEmpty(username)) {
            loginAttemptService.increaseFailCount(username);
        }
        // 创建登录日志（注意此时用户ID应为null）
        LoginLog loginLog = LoginLog.builder()
                .username(username)
                .ip(NetworkUtil.getClientIp(request))
                .loginStatus(false)
                .failureReason(result.getMessage())
                .userAgent(request.getHeader(HttpHeaders.USER_AGENT))
                .loginTime(new Date())
                .build();

        loginLogMapper.insert(loginLog);
        // 返回
        ObjectMapper objectMapper = new ObjectMapper();
        String s = objectMapper.writeValueAsString(result);
        PrintWriter writer = response.getWriter();
        writer.write(s);
        writer.flush();
        writer.close();
    }
}
