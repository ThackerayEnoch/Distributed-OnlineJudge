package com.doj.pojo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author ThackerayEnoch
 * @since 2025/2/23 19:46
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminCreateUserInfoDTO {
    @NotBlank(message = "用户名不能为空")
    private String username;
    @NotBlank(message = "密码不能为空")
    private String password;
    @NotBlank(message = "昵称不能为空")
    private String nickname;
    private String email;
    @NotNull(message = "首次登陆时是否需要修改密码不能为空")
    private Boolean needChangePassword;
    private String major;
    @NotNull(message = "过期时间不能为空")
    @Min(value = 0,message = "过期时间不能小于0")
    private Long expireTime;
}
