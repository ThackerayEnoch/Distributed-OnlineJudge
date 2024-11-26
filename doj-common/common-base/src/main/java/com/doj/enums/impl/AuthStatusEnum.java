package com.doj.enums.impl;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.doj.enums.BaseStatusEnum;

/**
 * Auth模块状态枚举
 *
 * @author ThackerayEnoch
 */
public enum AuthStatusEnum implements BaseStatusEnum {
    USERNAME_OR_PASSWORD_ERROR(11001,401, "用户名或密码错误"),
    USERNAME_OR_EMAIL_NOT_UNIQUE(11002, 401,"用户名或邮箱重复"),
    UNSUPPORTED_GRANT_TYPE(11003, 400,"不支持的认证模式"),
    USER_IS_BANNED(11004, 403,"用户已被封禁"),;

    @EnumValue
    private final int code;
    private final int httpCode;
    private final String name;

    AuthStatusEnum(int code,int httpCode, String name) {
        this.code = code;
        this.name = name;
        this.httpCode = httpCode;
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

    @Override
    public int getHttpCode() {
        return httpCode;
    }
}
