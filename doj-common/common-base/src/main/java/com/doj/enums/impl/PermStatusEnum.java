package com.doj.enums.impl;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.doj.enums.BaseStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 权限状态枚举
 * @author ThackerayEnoch
 * @since 2025/2/1 14:20
 **/
@Getter
@AllArgsConstructor
public enum PermStatusEnum implements BaseStatusEnum {
    PERM_NOT_FOUND(13001, "权限项不存在"),
    PERM_ALREADY_EXIST(13002, "权限项已存在"),
    ;
    @EnumValue
    private final int code;
    private final String name;

    @Override
    public String getEnumName() {
        return this.name();
    }
}