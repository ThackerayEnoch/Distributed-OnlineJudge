package com.doj.enums.impl;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.doj.enums.BaseStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
public enum GroupStatusEnum implements BaseStatusEnum {
    GROUP_NOT_EXIST(17001, "小组不存在"),
    GROUP_NOT_CREATOR(17002,"您不是创建者无法删除" );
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
