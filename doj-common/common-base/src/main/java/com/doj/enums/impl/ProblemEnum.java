package com.doj.enums.impl;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.doj.enums.BaseStatusEnum;
import lombok.*;

/**
 * 题目枚举
 *
 * @author ThackerayEnoch
 * @since 2025/2/7 13:19
 */
@Getter
@AllArgsConstructor
public enum ProblemEnum implements BaseStatusEnum {
    PROBLEM_NOT_FOUND(14001, "题目不存在"),
    PROBLEM_ALREADY_EXIST(14002, "题目已存在"),
    PROBLEM_CREATE_FAILED(14003, "题目创建失败"),
    PROBLEM_UPDATE_FAILED(14004, "题目更新失败"),
    MUST_HAVE_ONE_LANGUAGE(14005, "必须选择至少一种语言"),
    LANGUAGE_SAVE_FAILED(14006, "语言保存失败"),
    TESTCASE_NOT_FOUND(14007, "测试点不存在"),
    TESTCASE_READ_FAILED(14008, "测试点读取失败"),
    TESTCASE_UPLOAD_FAILED(14009, "测试点上传失败"),
    TESTCASE_UPDATE_FAILED(14010, "更新测试点失败"),
    TESTCASE_CREATE_FAILED(14011, "创建测试点失败"),
    TESTCASE_DELETE_FAILED(14012, "删除测试点失败"),
    TESTCASE_RENAME_FAILED(14013, "测试点重命名失败"),
    PROBLEM_ACCESS_DENIED(14014, "无权访问题目"),
    PROBLEM_NOT_EXIST_TEST_CASE(14015, "题目无测试文件，无法提交"),
    PROBLEM_NOT_IN_CONTEST(14016, "题目不在比赛中");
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
