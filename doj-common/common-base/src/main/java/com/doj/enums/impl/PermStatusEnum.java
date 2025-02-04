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
    ROLE_NOT_FOUND(13003, "角色不存在"),
    ROLE_ALREADY_EXIST(13004, "角色已存在"),
    ROLE_PERM_NOT_FOUND(13005, "角色权限项不存在"),
    ROLE_PERM_ALREADY_EXIST(13006, "角色权限项已存在"),
    ROLE_PERM_NOT_MATCH(13007, "角色权限项不匹配"),
    ROLE_USER_NOT_FOUND(13008, "角色用户不存在"),
    ROLE_USER_ALREADY_EXIST(13009, "角色用户已存在"),
    ;
    @EnumValue
    private final int code;
    private final String name;

    @Override
    public String getEnumName() {
        return this.name();
    }
}