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
    EXPORT_USERNAME_REPEAT(16003, "导入用户名重复"),
    PASSWORD_LENGTH_ERROR(16004,"请检查密码长度" ),
    USERNAME_LENGTH_ERROR(16005,"请检查用户名长度" ),
    UPDATE_ACCESS_DENIED(16006,"您没有权限更新 " ),
    PASSWORD_ERROR(17007,"密码错误 " ),
    USER_ALREADY_ENABLE(17008,"用户已全部启用"),
    PASSWORD_NOT_FOUND(17009,"密码非空" ),
    FIRST_UPDATE_REDIS_ERROR(17010,"首次修改密码更新用户token失败");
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
