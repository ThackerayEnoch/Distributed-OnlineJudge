package com.doj.enums.impl;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.doj.enums.BaseStatusEnum;
import lombok.AllArgsConstructor;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/3/18 14:34
 */
@AllArgsConstructor
public enum IssueStatusEnum implements BaseStatusEnum {
    ISSUE_NOT_FOUND(17001, "该问题不存在"),
    LABEL_NOT_FOUND(17002, "标签不存在"),
    ISSUE_CLOSED(17003, "该问题已关闭，无法回复"),
    INVALID_STATUS(17004, "无效状态"),
    FILE_NOT_EMPTY(17005, "文件列表不能为空"),
    FILE_FORMAT_ERROR(17006, "文件格式错误"),
    FILE_SAVE_ERROR(17007, "文件保存失败"),
    FILE_NOT_FOUND(17008,"文件不存在" );
    @EnumValue
    private final int code;
    private final String name;

    public static String getStrByCode(Integer status) {
        for (IssueStatusEnum value : IssueStatusEnum.values()) {
            if (value.getCode() == status) {
                return value.getName();
            }
        }
        return null;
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
        return this.name;
    }
}
