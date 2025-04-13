package com.doj.config;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.doj.constant.AuthConstants;
import com.doj.constant.HttpConstants;
import com.doj.domain.LoginLog;
import com.doj.enums.impl.AuthStatusEnum;
import com.doj.impl.UserDetailsServiceImpl;
import com.doj.mapper.LoginLogMapper;
import com.doj.model.ResultData;
import com.doj.util.NetworkUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpCookie;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AccountStatusException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import oshi.SystemInfo;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.Duration;
import java.util.Date;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @author ThackerayEnoch
 */
@Slf4j
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class AuthSecurityConfig {

    private final UserDetailsServiceImpl userDetailsService;

    private final StringRedisTemplate stringRedisTemplate;

    private final LoginLogMapper loginLogMapper;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(authorize -> authorize
                        .anyRequest().authenticated()
                )
                .formLogin(formLogin -> formLogin
                        .loginProcessingUrl(AuthConstants.LOGIN_URL)
                        .successHandler(authenticationSuccessHandler())
                        .failureHandler(authenticationFailureHandler())
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl(AuthConstants.LOGOUT_URL)
                        .logoutSuccessHandler(logoutSuccessHandler())
                        .permitAll()
                ).userDetailsService(userDetailsService);

        return http.build();
    }

    /**
     * 认证管理器
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    /**
     * 登录成功处理器
     */
    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {
        return (request, response, authentication) -> {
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
            tokenCookie.setHttpOnly(true);           // 设置为 HTTP Only
            tokenCookie.setSecure(false);            // 运行HTTP
            tokenCookie.setPath("/");                // Cookie 有效路径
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
        };
    }

    /**
     * 登录失败处理器
     */
    @Bean
    public AuthenticationFailureHandler authenticationFailureHandler() {
        return (request, response, exception) -> {
            response.setContentType(HttpConstants.APPLICATION_JSON);
            response.setCharacterEncoding(HttpConstants.UTF_8);
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            ResultData<?> result;
            if (exception instanceof BadCredentialsException) {
                // 用户名或密码错误
                result = ResultData.unauthorized(AuthStatusEnum.USERNAME_OR_PASSWORD_ERROR, null);
            } else if (exception instanceof UsernameNotFoundException) {
                // 用户不存在
                result = ResultData.unauthorized(AuthStatusEnum.USERNAME_OR_PASSWORD_ERROR, null);
            } else if (exception instanceof AccountStatusException) {
                // 账号被封禁
                result = ResultData.forbidden(AuthStatusEnum.USER_IS_BANNED, null);

            } else if (exception instanceof InternalAuthenticationServiceException) {
                // 未知异常
                result = ResultData.badRequest(AuthStatusEnum.UNSUPPORTED_GRANT_TYPE, exception.getMessage());
            } else {
                // 未知异常
                result = ResultData.internalServerError("未知异常");
            }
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
        };
    }

    /**
     * 登出成功处理器
     */
    @Bean
    public LogoutSuccessHandler logoutSuccessHandler() {
        return (request, response, authentication) -> {
            response.setContentType(HttpConstants.APPLICATION_JSON);
            response.setCharacterEncoding(HttpConstants.UTF_8);

            // 从 Cookie 中获取 token（假设 Cookie 名称为 "token"）
            String token = null;
            Cookie[] cookies = request.getCookies();
            if (cookies != null) {
                for (Cookie cookie : cookies) {
                    if (AuthConstants.AUTHORIZATION.equals(cookie.getName())) {
                        token = cookie.getValue();
                        // 创建一个同名的 Cookie 并设置为过期
                        Cookie deleteCookie = new Cookie(AuthConstants.AUTHORIZATION, null);
                        deleteCookie.setPath("/"); // 确保路径与创建时一致
                        deleteCookie.setHttpOnly(true); // 保持 HttpOnly 属性
                        deleteCookie.setMaxAge(0); // 设置为 0 立即过期
                        response.addCookie(deleteCookie);
                        break;
                    }
                }
            }
            stringRedisTemplate.delete(AuthConstants.LOGIN_TOKEN_PREFIX + token);
            ResultData<?> result = ResultData.ok("登出成功");
            ObjectMapper objectMapper = new ObjectMapper();
            String s = objectMapper.writeValueAsString(result);
            PrintWriter writer = response.getWriter();
            writer.write(s);
            writer.flush();
            writer.close();
        };
    }

    /**
     * 密码加密器
     */
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SystemInfo systemInfo() {
        return new SystemInfo();
    }
}
