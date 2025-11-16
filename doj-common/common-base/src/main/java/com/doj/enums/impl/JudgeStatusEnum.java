package com.doj.enums.impl;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.doj.enums.BaseStatusEnum;
/**
 * Judge模块业务状态码枚举
 * @author ThackerayEnoch
 * @since 2025/1/10 19:54
 **/
public enum JudgeStatusEnum implements BaseStatusEnum {
    INVALID_TOKEN(12001,"无效token"),
    TOKEN_EXPIRED(12002,"token已过期"),
    JUDGE_NOT_FOUND(12003,"判题记录不存在"),
    REJUDGE_TYPE_NOT_SUPPORT(12004,"重判类型不支持"),
    PARAM_REQUIRED(12005,"必要参数不能为空"),
    INVALID_PARAM(12006,"非法参数"),
    REMOTE_JUDGE_ACCOUNT_NOT_AVAILABLE(12007,"无可用远程账号" ), SPJ_COMPILE_FAILED(12008,"编译失败" );
    @EnumValue
    private final int code;
    private final String name;

    JudgeStatusEnum(int code, String name) {
        this.code = code;
        this.name = name;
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
