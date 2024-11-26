package com.doj.enums.impl;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.doj.enums.BaseStatusEnum;

/**
 * 通用模块状态枚举
 * @author ThackerayEnoch
 */
public enum CommonStatusEnum implements BaseStatusEnum {
    SUCCESS(10000,200, "请求成功"),
    CREATED(10001,201, "创建成功"),
    ACCEPTED(10002,202, "请求已被接受"),
    NO_CONTENT(10003,204, "请求已被处理"),
    BAD_REQUEST(10004,400,"参数校验错误"),
    INTERNAL_SERVER_ERROR(10005,500, "服务器异常"),
    GONE(10006,410, "资源已被删除"),
    TOO_MANY_REQUESTS(10007,400, "请求过于频繁"),
    UNAUTHORIZED(10008,401, "访问令牌不合法"),
    ACCESS_DENIED(10009,403, "没有权限访问该资源"),
    NOT_FOUND(10010,404, "资源不存在"),
    METHOD_NOT_ALLOWED(10011,405, "请求方法不支持"),;

    @EnumValue
    private final int code;
    private final int httpCode;
    private final String name;

    CommonStatusEnum(int code,int httpCode, String name) {
        this.code = code;
        this.httpCode =httpCode;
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
    @Override
    public int getHttpCode(){
        return httpCode;
    }
}
