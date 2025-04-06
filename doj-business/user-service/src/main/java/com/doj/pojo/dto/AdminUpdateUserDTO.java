package com.doj.pojo.dto;

import com.doj.validator.StrongPassword;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

/**
 * @author ThackerayEnoch
 * @since 2025/2/23 19:54
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminUpdateUserDTO {
    @NotNull(message = "用户ID不能为空")
    private Long id;
    @NotBlank(message = "昵称不能为空")
    private String nickname;
    @Length(min = 8, max = 20, message = "密码长度必须在8-20之间")
    @StrongPassword
    private String password;
    @NotNull(message = "状态不能为空")
    private Boolean status;
}
