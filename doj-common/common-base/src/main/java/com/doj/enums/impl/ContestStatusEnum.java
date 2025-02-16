package com.doj.enums.impl;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.doj.enums.BaseStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ContestStatusEnum implements BaseStatusEnum {
    DATE_FORMAT_ERROR(14001, "日期格式错误"),
    TITLE_REPEAT(14002, "作业标题重复"),
    CONTEST_SAVE_ERROR (14003, "作业保存失败"),
    CONTEST_NOT_EXIST(14004, "作业不存在"),;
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
