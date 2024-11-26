package com.doj.config;

import com.doj.enums.impl.CommonStatusEnum;
import com.doj.exception.APIException;
import feign.Response;
import feign.codec.ErrorDecoder;
import org.springframework.http.HttpStatus;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2024/10/21 19:35
 */
public class FeignErrorDecoder implements ErrorDecoder {
    private final ErrorDecoder defaultErrorDecoder = new Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        HttpStatus status = HttpStatus.valueOf(response.status());

        // 根据 HTTP 响应状态自定义异常处理
        return switch (status) {
            case NOT_FOUND -> new APIException(CommonStatusEnum.NOT_FOUND, "Resource not found: " + methodKey);
            case BAD_REQUEST -> new APIException(CommonStatusEnum.BAD_REQUEST, "Invalid request: " + methodKey);
            case INTERNAL_SERVER_ERROR -> new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "Internal server error: " + methodKey);
            default ->
                // 如果没有特定处理，使用默认的错误解码器
                    defaultErrorDecoder.decode(methodKey, response);
        };
    }
}
