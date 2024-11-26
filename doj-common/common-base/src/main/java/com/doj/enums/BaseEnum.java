package com.doj.enums;

import cn.hutool.core.util.StrUtil;

/**
 * 基础枚举接口
 *
 * @author ThackerayEnoch
 */
public interface BaseEnum {
    /**
     * 根据提供的值获取指定枚举类的实例。
     * 值可以是数值代码或枚举名称。
     *
     * @param <T>   枚举的类型
     * @param clazz 枚举的类
     * @param value 要匹配的值，可以是枚举的代码或名称
     * @return 匹配的枚举实例，如果没有匹配则返回 null
     */
    static <T extends BaseEnum> T getInstance(Class<T> clazz, String value) {
        T[] constants = clazz.getEnumConstants();
        for (T t : constants) {
            if (StrUtil.isNumeric(value)) {
                if (t.getCode() == Integer.parseInt(value)) {
                    return t;
                }
            } else {
                if (t.getEnumName().equals(value)) {
                    return t;
                }
            }
        }
        return null;
    }

    int getCode();

    String getName();

    String getEnumName();
}
