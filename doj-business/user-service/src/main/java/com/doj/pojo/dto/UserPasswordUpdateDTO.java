package com.doj.pojo.dto;

import com.doj.validator.StrongPassword;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/3/24 23:19
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserPasswordUpdateDTO {
    @NotBlank(message = "旧密码不能为空")
    @Length(min = 8, max = 20, message = "密码长度必须在8-20之间")
    private String oldPassword;
    @NotBlank(message = "新密码不能为空")
    @Length(min = 8, max = 20, message = "密码长度必须在8-20之间")
    @StrongPassword
    private String newPassword;
}
