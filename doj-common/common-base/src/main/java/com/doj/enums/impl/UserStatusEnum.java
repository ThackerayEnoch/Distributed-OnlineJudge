package com.doj.enums.impl;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.doj.enums.BaseStatusEnum;
import lombok.AllArgsConstructor;

/**
 * @author ThackerayEnoch
 * @since 2025/2/23 19:58
 */
@AllArgsConstructor
public enum UserStatusEnum implements BaseStatusEnum {
    USER_NOT_FOUND(16001, "用户不存在"),
    USER_ALREADY_EXIST(16002, "用户已存在"),
    EXPORT_USERNAME_REPEAT(16003, "导入用户名重复"),;
    @EnumValue
    private final int code;
    private final String name;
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
        return this.name;
    }
}
