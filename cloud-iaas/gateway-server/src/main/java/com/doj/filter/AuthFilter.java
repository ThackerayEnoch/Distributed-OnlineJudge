package com.doj.filter;

import com.doj.config.WhiteUrlsConfig;
import com.doj.constant.AuthConstants;
import com.doj.constant.HttpConstants;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.model.ResultData;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.http.HttpCookie;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Date;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

/**
 * 全局token过滤器
 * 前后端约定好令牌存放的位置：请求头的Authorization bearer token
 *
 * @author ThackerayEnoch
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class AuthFilter implements GlobalFilter, Ordered {

    private final WhiteUrlsConfig whiteUrlsConfig;

    private final StringRedisTemplate stringRedisTemplate;

    private static final DefaultRedisScript<Long> RENEW_TTL_SCRIPT = new DefaultRedisScript<>(
            "if redis.call('EXISTS', KEYS[1]) == 0 then return 0; end;" +
                    "local userToken = redis.call('GET', KEYS[2]);" +
                    "if (not userToken) or (userToken ~= ARGV[2]) then return 0; end;" +
                    "redis.call('EXPIRE', KEYS[1], ARGV[1]);" +
                    "redis.call('EXPIRE', KEYS[2], ARGV[1]);" +
                    "return 1;",
            Long.class
    );

    /**
     * 校验token
     * 1.获取请求路径
     * 2.判断请求路径是否可以放行
     * 放行：不需要验证身份
     * 不放行：需要对其进行身份的认证
     *
     * @param exchange
     * @param chain
     * @return
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // 获取请求对象
        ServerHttpRequest request = exchange.getRequest();
        // 获取请求路径
        String path = request.getPath().toString();
        // 可以在这里记录日志或将信息存入上下文中
        exchange.getAttributes().put("method", request.getMethod().toString());
        exchange.getAttributes().put("path", path);
        // 判断当前请求路径是否需要放行，是否存在于白名单中
        if (whiteUrlsConfig.getAllowUrls().contains(path)) {
            // 包含：请求路径包含在白名单中，即需要放行
            log.atInfo().log("白名单路径放行，时间:{},请求API路径:{}", new Date(), path);
            return chain.filter(exchange);
        }

        // 请求路径不包含在白名单中，需要对其进行身份验证
        // 从 Cookie 中获取 token（假设 Cookie 名称为 "token"）
        HttpCookie tokenCookie = request.getCookies().getFirst(AuthConstants.AUTHORIZATION);
        String tokenValue = (tokenCookie != null) ? tokenCookie.getValue() : null;

        // 判断是否有值
        if (StringUtils.hasText(tokenValue)) {
            String tokenKey = AuthConstants.LOGIN_TOKEN_PREFIX + tokenValue;
            // 判断 token 值是否在 Redis 中存在
            if (stringRedisTemplate.hasKey(tokenKey)) {
                // 获取token的剩余有效时间
                Long expire = stringRedisTemplate.getExpire(tokenKey);
                if (ObjectUtils.isNotEmpty(expire) && expire < AuthConstants.TOKEN_EXPIRE_THRESHOLD_TIME) {
                    // 如果剩余有效时间小于规定的时间，重新设置token与用户映射的有效时间
                    renewTokenTtl(tokenKey, tokenValue);
                }
                // 身份验证通过，放行
                return chain.filter(exchange);
            }
        }

        // 流程如果走到这：说明验证身份没有通过或请求不合法
        log.error("拦截非法请求，时间:{},请求API路径:{}", new Date(), path);

        // 获取响应对象
        ServerHttpResponse response = exchange.getResponse();
        // 设置响应头信息
        response.getHeaders().set(HttpConstants.CONTENT_TYPE, HttpConstants.APPLICATION_JSON);
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        // 设置响应消息
        // Result<Object> common = Result.fail(BusinessEnum.UN_AUTHORIZATION);
        ResultData<?> result = ResultData.unauthorized(CommonStatusEnum.UNAUTHORIZED, null);

        // 创建一个objectMapper对象
        ObjectMapper objectMapper = new ObjectMapper();
        byte[] bytes = new byte[0];
        try {
            bytes = objectMapper.writeValueAsBytes(result);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        DataBuffer dataBuffer = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(dataBuffer));
    }

    private void renewTokenTtl(String tokenKey, String tokenValue) {
        String userJsonStr = stringRedisTemplate.opsForValue().get(tokenKey);
        if (!StringUtils.hasText(userJsonStr)) {
            return;
        }

        Long uid = null;
        try {
            JsonNode node = new ObjectMapper().readTree(userJsonStr);
            JsonNode uidNode = node.get("uid");
            if (uidNode != null && uidNode.isNumber()) {
                uid = uidNode.asLong();
            }
        } catch (Exception e) {
            log.warn("续签token解析失败: tokenKey={}, err={}", tokenKey, e.getMessage());
        }

        if (uid == null) {
            return;
        }

        String userKey = AuthConstants.LOGIN_USER_PREFIX + uid;
        stringRedisTemplate.execute(
                RENEW_TTL_SCRIPT,
                Arrays.asList(tokenKey, userKey),
                String.valueOf(AuthConstants.TOKEN_TIME),
                tokenValue
        );
    }

    @Override
    public int getOrder() {
        return -5;
    }
}
