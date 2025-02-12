package com.doj.enums.impl;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.doj.enums.BaseStatusEnum;
import lombok.*;

/**
 * 题目枚举
 * @author ThackerayEnoch
 * @since 2025/2/7 13:19
 */
@Getter
@AllArgsConstructor
public enum ProblemEnum implements BaseStatusEnum {
    PROBLEM_NOT_FOUND(12001, "题目不存在"),
    PROBLEM_ALREADY_EXIST(12002, "题目已存在"),
    PROBLEM_CREATE_FAILED(12003, "题目创建失败"),
    PROBLEM_UPDATE_FAILED(12004, "题目更新失败"),
    MUST_HAVE_ONE_LANGUAGE(12005, "必须选择至少一种语言"),
    LANGUAGE_SAVE_FAILED(12006, "语言保存失败"),
    TESTCASE_NOT_FOUND(12007, "测试点不存在"),
    TESTCASE_READ_FAILED(12008, "测试点读取失败"),
    TESTCASE_UPLOAD_FAILED(12009, "测试点上传失败"),
    TESTCASE_UPDATE_FAILED(12010,"更新测试点失败" ),
    TESTCASE_CREATE_FAILED(12011,"创建测试点失败" ),
    TESTCASE_DELETE_FAILED(12012,"删除测试点失败" );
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
