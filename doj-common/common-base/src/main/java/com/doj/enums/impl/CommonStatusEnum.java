package com.doj.enums.impl;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.doj.enums.BaseStatusEnum;

/**
 * 通用模块状态枚举
 *
 * @author ThackerayEnoch
 */
public enum CommonStatusEnum implements BaseStatusEnum {
    SUCCESS(10000, "请求成功"),
    CREATED(10001, "创建成功"),
    ACCEPTED(10002, "请求已被接受"),
    NO_CONTENT(10003, "请求已被处理"),
    BAD_REQUEST(10004, "参数校验错误"),
    INTERNAL_SERVER_ERROR(10005, "服务器异常"),
    GONE(10006, "资源已被删除"),
    TOO_MANY_REQUESTS(10007, "请求过于频繁"),
    UNAUTHORIZED(10008, "访问令牌不合法"),
    ACCESS_DENIED(10009, "没有权限访问该资源"),
    NOT_FOUND(10010, "资源不存在"),
    METHOD_NOT_ALLOWED(10011, "请求方法不支持"),
    FILE_NOT_EMPTY(10012, "文件列表不能为空"),
    FILE_FORMAT_ERROR(10013, "文件格式错误"),
    FILE_SAVE_ERROR(10014, "文件保存失败"),
    FILE_NOT_FOUND(10015, "文件不存在"),
    DUPLICATE_KEY(10016, "数据已存在"), INVALID_FILE_NAME(10017,"文件名非法" );

    @EnumValue
    private final int code;
    private final String name;

    CommonStatusEnum(int code, String name) {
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
