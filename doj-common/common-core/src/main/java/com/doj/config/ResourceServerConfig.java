package com.doj.config;

import com.doj.constant.HttpConstants;
import com.doj.constant.ResourceConstants;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.filter.TokenTranslationFilter;
import com.doj.model.ResultData;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.PrintWriter;

/**
 * Spring Security 安全框架的资源服务器配置类
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class ResourceServerConfig {

    @Autowired
    private TokenTranslationFilter tokenTranslationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // 关闭跨站请求伪造
        http.csrf(AbstractHttpConfigurer::disable);

        // 关闭跨域请求
        http.cors(AbstractHttpConfigurer::disable);

        // 关闭 session 策略
        http.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        // 添加 token 解析过滤器，将 token 转换为 security 能认证的用户信息
        http.addFilterBefore(tokenTranslationFilter, UsernamePasswordAuthenticationFilter.class);

        // 配置异常处理
        http.exceptionHandling(exceptions ->
                exceptions.authenticationEntryPoint(authenticationEntryPoint()) // 未携带 token 请求处理
                        .accessDeniedHandler(accessDeniedHandler()) // 携带 token 但权限不足请求处理
        );

        // 配置 URL 访问规则
        http.authorizeHttpRequests(authorize ->
                authorize.requestMatchers(ResourceConstants.RESOURCE_ALLOW_URLS)
                        .permitAll() // 放行指定的 URL
                        .anyRequest().authenticated() // 其他请求需要认证
        );

        return http.build();
    }

    /**
     * 处理：请求没有携带 token
     *
     * @return AuthenticationEntryPoint
     */
    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint() {
        return (request, response, authException) -> {
            // 设置响应头信息
            response.setContentType(HttpConstants.APPLICATION_JSON);
            response.setCharacterEncoding(HttpConstants.UTF_8);

            // 创建项目统一响应结果对象
            ResultData<?> result = ResultData.unauthorized(CommonStatusEnum.UNAUTHORIZED, null);
            ObjectMapper objectMapper = new ObjectMapper();
            String s = objectMapper.writeValueAsString(result);
            PrintWriter writer = response.getWriter();
            writer.write(s);
            writer.flush();
            writer.close();
        };
    }

    /**
     * 处理：携带 token 但权限不足的情况
     *
     * @return AccessDeniedHandler
     */
    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        return (request, response, accessDeniedException) -> {
            // 设置响应头信息
            response.setContentType(HttpConstants.APPLICATION_JSON);
            response.setCharacterEncoding(HttpConstants.UTF_8);

            // 创建项目统一响应结果对象
            ResultData<?> result = ResultData.forbidden(CommonStatusEnum.ACCESS_DENIED, null);
            ObjectMapper objectMapper = new ObjectMapper();
            String s = objectMapper.writeValueAsString(result);
            PrintWriter writer = response.getWriter();
            writer.write(s);
            writer.flush();
            writer.close();
        };
    }
}
