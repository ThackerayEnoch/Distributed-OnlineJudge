package com.doj.pojo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/3/24 23:17
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserInfoUpdateDTO {
    @NotBlank(message = "昵称不能为空")
    @Length(min = 2, max = 20, message = "昵称长度必须在2-20之间")
    private String nickname;

    @NotEmpty(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    @Length(min = 6, max = 64, message = "昵称长度必须在6-64之间")
    private String email;
}
