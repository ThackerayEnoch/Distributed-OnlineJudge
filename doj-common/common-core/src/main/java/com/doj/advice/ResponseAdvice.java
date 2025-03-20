package com.doj.advice;

import com.alibaba.fastjson2.JSON;
import com.doj.model.ResultData;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.core.MethodParameter;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

/**
 * 拦截Controller的返回 打包成ResultData返回
 *
 * @author ThackerayEnoch
 * @since 2024/10/9 22:39
 */
@ControllerAdvice
@RequiredArgsConstructor
public class ResponseAdvice implements ResponseBodyAdvice<Object> {

    private final ObjectMapper objectMapper;

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {
        // 如果返回的对象本身就是ResultData类型 则直接返回
        if (body instanceof ResultData || body instanceof ResponseEntity) {
            return body;
        }
        // 如果是 Resource 类型，也直接返回，避免封装
        if (body instanceof Resource) {
            return body;
        }
        // 修复返回类型是String导致的异常
        if (body instanceof String) {
            return JSON.toJSONString(ResultData.ok(body));
        }
        // 对其他类型的对象进行统一处理
        return ResultData.ok(body);
    }
}
