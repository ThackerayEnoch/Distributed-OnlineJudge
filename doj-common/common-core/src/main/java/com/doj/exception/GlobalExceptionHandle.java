package com.doj.exception;

import com.doj.domain.LogError;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.mapper.LogErrorMapper;
import com.doj.model.ResultData;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 全局异常处理
 *
 * @author ThackerayEnoch
 * @since 2024/9/2 下午7:53
 */
@Slf4j
@ResponseBody
@RestControllerAdvice
public class GlobalExceptionHandle {
    private final LogErrorMapper logErrorMapper;

    public GlobalExceptionHandle(LogErrorMapper logErrorMapper) {
        this.logErrorMapper = logErrorMapper;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResultData<?> methodArgumentNotValidExceptionHandler(MethodArgumentNotValidException e) {
        // 从异常对象中拿到所有ObjectError对象
        List<ObjectError> allErrors = e.getBindingResult().getAllErrors();
        // 提取所有错误提示信息并用换行符分隔
        String errorMessages = allErrors.stream()
                .map(ObjectError::getDefaultMessage)
                .collect(Collectors.joining("\n"));
        // 返回包含错误信息的ResultData对象
        return ResultData.badRequest(CommonStatusEnum.BAD_REQUEST, errorMessages);
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ResultData<?> accessDeniedExceptionHandler(AccessDeniedException e) {
        return ResultData.forbidden(CommonStatusEnum.ACCESS_DENIED, e.getMessage());
    }

    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ResultData<?> authenticationExceptionHandler(AuthenticationException e) {
        return ResultData.unauthorized(CommonStatusEnum.UNAUTHORIZED, e.getMessage());
    }

    /**
     * APIException捕捉 统一设置HTTP状态码
     */
    @ExceptionHandler(APIException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResultData<?> apiExceptionHandler(APIException e) {
        // 打包返回
        return ResultData.fail(e.getStatus().getCode(), e.getStatus().getName(), e.getMessage());
    }

    /**
     * 系统异常 预期以外异常
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(value = HttpStatus.INTERNAL_SERVER_ERROR)
    public ResultData<?> handleUnexpectedServer(Exception ex, HttpServletRequest request) {
        LogError logEntity = LogError.builder()
                .timestamp(new Date())
                .errorLevel("ERROR")
                .exceptionClass(ex.getClass().getName())
                .errorMessage(ex.getMessage())
                .requestUri(request.getRequestURI())
                .httpMethod(request.getMethod())
                .clientIp(request.getRemoteAddr())
                .build();
        logErrorMapper.insert(logEntity);
        log.atError().log(ex.getMessage());
        return ResultData.internalServerError(ex.getMessage());
    }

    /**
     * 所以异常的拦截
     */
    @ExceptionHandler(Throwable.class)
    @ResponseStatus(value = HttpStatus.INTERNAL_SERVER_ERROR)
    public ResultData<?> exception(Throwable ex, HttpServletRequest request) {
        LogError logEntity = LogError.builder()
                .timestamp(new Date())
                .errorLevel("ERROR")
                .exceptionClass(ex.getClass().getName())
                .errorMessage(ex.getMessage())
                .requestUri(request.getRequestURI())
                .httpMethod(request.getMethod())
                .clientIp(request.getRemoteAddr())
                .build();
        logErrorMapper.insert(logEntity);
        log.atError().log(ex.getMessage());
        return ResultData.internalServerError(ex.getMessage());
    }
}
