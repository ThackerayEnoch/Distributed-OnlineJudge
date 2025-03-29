package com.doj.enums.impl;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.doj.enums.BaseStatusEnum;
import lombok.AllArgsConstructor;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/3/29 14:55
 */
@AllArgsConstructor
public enum NoticeStatusEnum implements BaseStatusEnum {
    NOTICE_TITLE_ALREADY_EXIST(18001,"公告标题已存在"),
    NOTICE_NOT_FOUND(18002,"公告不存在"),;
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
        return this.name();
    }
}
