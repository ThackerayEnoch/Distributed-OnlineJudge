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
        // 1. 账号密码基础错误
        EXCEPTION_MAPPINGS.put(BadCredentialsException.class,
                ResultData.badRequest(AuthStatusEnum.USERNAME_OR_PASSWORD_ERROR, null));
        EXCEPTION_MAPPINGS.put(UsernameNotFoundException.class,
                ResultData.badRequest(AuthStatusEnum.USERNAME_OR_PASSWORD_ERROR, null));

        // 2. 账号状态异常细化（替换原有的模糊捕获）
        // 账号被禁用/封禁
        EXCEPTION_MAPPINGS.put(DisabledException.class,
                ResultData.forbidden(AuthStatusEnum.USER_IS_BANNED, null));
        // 账号已过期
        EXCEPTION_MAPPINGS.put(AccountExpiredException.class,
                ResultData.forbidden(AuthStatusEnum.ACCOUNT_EXPIRED, null));
        // 账号被锁定（可选补充：比如输错密码5次临时锁定）
        EXCEPTION_MAPPINGS.put(LockedException.class,
                ResultData.forbidden(AuthStatusEnum.USER_ACCOUNT_LOCKED, null));
        // 凭证/密码已过期（可选补充）
        EXCEPTION_MAPPINGS.put(CredentialsExpiredException.class,
                ResultData.forbidden(AuthStatusEnum.PASSWORD_EXPIRED, null));

        // 兜底的账号状态异常（防止漏掉其他子类）
        EXCEPTION_MAPPINGS.put(AccountStatusException.class,
                ResultData.forbidden(AuthStatusEnum.USER_IS_BANNED, null));

        // 3. 验证码及凭证不足异常
        // 对应你 validate 方法中抛出的 InsufficientAuthenticationException
        EXCEPTION_MAPPINGS.put(InsufficientAuthenticationException.class,
                ResultData.badRequest(AuthStatusEnum.CAPTCHA_ERROR_OR_REQUIRED, null));

        // 4. 其他策略及系统级异常
        EXCEPTION_MAPPINGS.put(ProviderNotFoundException.class,
                ResultData.badRequest(AuthStatusEnum.UNSUPPORTED_GRANT_TYPE, null));
        EXCEPTION_MAPPINGS.put(AuthenticationCredentialsNotFoundException.class,
                ResultData.badRequest(AuthStatusEnum.SESSION_ID_NOT_FOUND, null));
        EXCEPTION_MAPPINGS.put(InternalAuthenticationServiceException.class,
                ResultData.internalServerError("内部异常，请联系管理员处理"));
    }

    public static ResultData<Object> handleAuthenticationException(Exception exception) {
        // 先尝试精准匹配异常类
        ResultData<Object> result = EXCEPTION_MAPPINGS.get(exception.getClass());
        if (result != null) {
            return result;
        }

        // 如果没有精准匹配，通过 instanceof 检查是否是继承体系内的类（例如某些自定义的 AccountStatusException 子类）
        if (exception instanceof AccountStatusException) {
            return EXCEPTION_MAPPINGS.get(AccountStatusException.class);
        }

        return EXCEPTION_MAPPINGS.getOrDefault(exception.getClass(),
                ResultData.internalServerError("未知异常，请联系管理员处理"));
    }
}
