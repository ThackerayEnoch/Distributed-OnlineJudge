package com.doj.config;

import com.doj.authentication.HustOJSessionAuthenticationProvider;
import com.doj.authentication.NormalAuthenticationFailureHandler;
import com.doj.authentication.NormalAuthenticationSuccessHandler;
import com.doj.constant.AuthConstants;
import com.doj.constant.HttpConstants;
import com.doj.factory.CaptchaContext;
import com.doj.filter.IpLoginRateLimitFilter;
import com.doj.filter.LoginAuthenticationFilter;
import com.doj.filter.TokenTranslationFilter;
import com.doj.impl.UserDetailsServiceImpl;
import com.doj.model.ResultData;
import com.doj.service.TokenService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.*;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import oshi.SystemInfo;

import java.io.PrintWriter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * @author ThackerayEnoch
 */
@Slf4j
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class AuthSecurityConfig {

    private final UserDetailsServiceImpl userDetailsService;

    private final TokenService tokenService;
    private final CaptchaContext captchaContext;

    private final HustOJSessionAuthenticationProvider hustOJSessionAuthenticationProvider;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   LoginAuthenticationFilter loginAuthenticationFilter,
                                                   IpLoginRateLimitFilter ipLoginRateLimitFilter,
                                                   TokenTranslationFilter tokenTranslationFilter, AuthenticationManager authManager) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/metrics/system").permitAll() // 放行监控接口
                        .requestMatchers("/captcha/**").permitAll() // 放行验证码校验接口
                        .anyRequest().authenticated()
                )
                .authenticationManager(authManager)
                .addFilterBefore(ipLoginRateLimitFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterAt(loginAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                // 添加 token 解析过滤器，将 token 转换为 security 能认证的用户信息
                .addFilterBefore(tokenTranslationFilter, UsernamePasswordAuthenticationFilter.class)
                .logout(logout -> logout
                        .logoutUrl(AuthConstants.LOGOUT_URL)
                        .logoutSuccessHandler(logoutSuccessHandler(tokenService))
                        .permitAll()
                ).userDetailsService(userDetailsService);

        return http.build();
    }

    @Bean
    public LoginAuthenticationFilter loginAuthenticationFilter(
            AuthenticationManager authenticationManager,
            NormalAuthenticationSuccessHandler successHandler,
            NormalAuthenticationFailureHandler failureHandler) {
        LoginAuthenticationFilter filter = new LoginAuthenticationFilter(authenticationManager, captchaContext);
        filter.setAuthenticationSuccessHandler(successHandler);
        filter.setAuthenticationFailureHandler(failureHandler);
        return filter;
    }

    /**
     * 认证管理器
     */
    @Bean
    public AuthenticationManager authenticationManager() {
        return new ProviderManager(Arrays.asList(
                daoAuthenticationProvider(),
                hustOJSessionAuthenticationProvider
        ));
    }

    /**
     * 登出成功处理器
     */
    @Bean
    public LogoutSuccessHandler logoutSuccessHandler(TokenService tokenService) {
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
            // 安全删除token
            tokenService.deleteToken(token);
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
    public PasswordEncoder passwordEncoder() {
        // 新密码用 bcrypt
        String idForEncode = "bcrypt";
        Map<String, PasswordEncoder> encoders = new HashMap<>();
        encoders.put("bcrypt", new BCryptPasswordEncoder());
        encoders.put("md5", new OldPasswordEncoder());
        return new DelegatingPasswordEncoder(idForEncode, encoders);
    }

    @Bean
    public SystemInfo systemInfo() {
        return new SystemInfo();
    }

    @Bean
    public DaoAuthenticationProvider daoAuthenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }
}
