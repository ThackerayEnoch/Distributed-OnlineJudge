package com.doj.validator;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/4/1 12:21
 */
import cn.hutool.core.util.StrUtil;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class StrongPasswordValidator implements ConstraintValidator<StrongPassword, String> {

    // 强密码正则表达式：至少8位，包含大小写字母、数字和特殊字符
    private static final String PASSWORD_PATTERN =
        "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#$%^&*])[A-Za-z0-9!@#$%^&*]{8,}$";

    @Override
    public void initialize(StrongPassword constraintAnnotation) {
        // 初始化方法，可以忽略
    }

    @Override
    public boolean isValid(String password, ConstraintValidatorContext context) {
        // 如果密码为空，直接返回 false
        if (StrUtil.isBlank(password)) {
            return false;
        }
        // 使用 Hutool 的正则工具校验密码
        return cn.hutool.core.util.ReUtil.isMatch(PASSWORD_PATTERN, password);
    }
}
