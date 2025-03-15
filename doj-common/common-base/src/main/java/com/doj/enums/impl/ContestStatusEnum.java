package com.doj.enums.impl;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.doj.enums.BaseStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author ThackerayEnoch
 */

@Getter
@AllArgsConstructor
public enum ContestStatusEnum implements BaseStatusEnum {
    DATE_FORMAT_ERROR(15001, "日期格式错误"),
    TITLE_REPEAT(15002, "作业标题重复"),
    CONTEST_SAVE_ERROR(15003, "作业保存失败"),
    CONTEST_NOT_EXIST(15004, "作业不存在"),
    CONTEST_PROBLEM_NOT_EXIST(15005, "作业题目不存在"),
    CONTEST_ACCESS_DENIED(15006, "无权访问作业"),
    CONTEST_NOT_START(15007, "作业未开始"),
    CONTEST_END(15008, "作业已结束"),
    TYPE_NOT_SUPPORT(15009, "类型不支持");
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
