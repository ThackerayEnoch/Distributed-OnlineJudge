package com.doj.enums.impl;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.doj.enums.BaseStatusEnum;

/**
 * Auth模块状态枚举
 *
 * @author ThackerayEnoch
 */
public enum AuthStatusEnum implements BaseStatusEnum {
    USERNAME_OR_PASSWORD_ERROR(11001, "用户名或密码错误"),
    USERNAME_OR_EMAIL_NOT_UNIQUE(11002, "用户名或邮箱重复"),
    UNSUPPORTED_GRANT_TYPE(11003, "不支持的认证模式"),
    USER_IS_BANNED(11004, "用户已被封禁"),
    TOKEN_EXPIRED(11005, "Token已过期"),
    INVALID_SESSION_ID(11006, "无效SESSION ID"),
    SESSION_ID_NOT_FOUND(11007,"SESSION已失效，请重新登陆旧OJ" ),
    IP_STRATEGY_FORBIDDEN(11008, "IP登录策略禁止登录"),
    ACCOUNT_EXPIRED(11009, "账号已过期"),
    BAD_CREDENTIALS(11010,"凭据异常" ),
    CAPTCHA_ERROR_OR_REQUIRED(11011, "验证码错误或必填"),
    USER_ACCOUNT_LOCKED(11012, "账号被锁定"),
    PASSWORD_EXPIRED(11013, "密码已过期");


    @EnumValue
    private final int code;
    private final String name;

    AuthStatusEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    @Override
    public int getCode() {
        return code;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getEnumName() {
        return this.name();
    }

}
