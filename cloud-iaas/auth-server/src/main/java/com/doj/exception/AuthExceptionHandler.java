package com.doj.exception;

import com.doj.enums.impl.AuthStatusEnum;
import com.doj.model.ResultData;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.HashMap;
import java.util.Map;

/**
 * @author ThackerayEnoch
 * @since 2025/4/29 10:53
 */

public class AuthExceptionHandler {

    private static final Map<Class<? extends Exception>, ResultData<Object>> EXCEPTION_MAPPINGS = new HashMap<>();

    static {
        EXCEPTION_MAPPINGS.put(BadCredentialsException.class,
                ResultData.badRequest(AuthStatusEnum.USERNAME_OR_PASSWORD_ERROR, null));
        EXCEPTION_MAPPINGS.put(UsernameNotFoundException.class,
                ResultData.badRequest(AuthStatusEnum.USERNAME_OR_PASSWORD_ERROR, null));
        EXCEPTION_MAPPINGS.put(AccountStatusException.class,
                ResultData.forbidden(AuthStatusEnum.USER_IS_BANNED, null));
        EXCEPTION_MAPPINGS.put(DisabledException.class,
                ResultData.forbidden(AuthStatusEnum.IP_STRATEGY_FORBIDDEN, null));
        EXCEPTION_MAPPINGS.put(AccountExpiredException.class,
                ResultData.forbidden(AuthStatusEnum.ACCOUNT_EXPIRED, null));
        EXCEPTION_MAPPINGS.put(ProviderNotFoundException.class,
                ResultData.badRequest(AuthStatusEnum.UNSUPPORTED_GRANT_TYPE, null));
        EXCEPTION_MAPPINGS.put(AuthenticationCredentialsNotFoundException.class,
                ResultData.badRequest(AuthStatusEnum.SESSION_ID_NOT_FOUND, null));
        EXCEPTION_MAPPINGS.put(InternalAuthenticationServiceException.class,
                ResultData.internalServerError("内部异常，请联系管理员处理"));
    }

    public static ResultData<Object> handleAuthenticationException(Exception exception) {
        return EXCEPTION_MAPPINGS.getOrDefault(exception.getClass(),
                ResultData.internalServerError("未知异常，请联系管理员处理"));
    }
}
