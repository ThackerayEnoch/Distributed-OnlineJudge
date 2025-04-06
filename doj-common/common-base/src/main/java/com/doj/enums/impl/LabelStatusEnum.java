package com.doj.enums.impl;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.doj.enums.BaseStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/4/4 16:04
 */
@Getter
@AllArgsConstructor
public enum LabelStatusEnum implements BaseStatusEnum {
    LABEL_NAME_DUPLICATE(18001, "标签名重复"),
    LABEL_NOT_FOUND(18002,"标签不存在" ),
    LABEL_CANNOT_DELETE(18003,"系统预留标签不可删除" );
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
