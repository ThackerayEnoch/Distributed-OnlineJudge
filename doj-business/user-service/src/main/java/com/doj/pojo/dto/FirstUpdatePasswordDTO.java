package com.doj.pojo.dto;

import com.doj.validator.StrongPassword;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/3/29 22:03
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FirstUpdatePasswordDTO {
    @NotBlank(message = "密码不能为空")
    @Length(min = 8, max = 20, message = "密码长度必须在8-20之间")
    @StrongPassword
    private String password;
}
