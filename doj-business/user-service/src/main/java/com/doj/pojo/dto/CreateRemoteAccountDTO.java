package com.doj.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/20 13:30
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateRemoteAccountDTO {
    @NotBlank(message = "远程OJ不能为空")
    String oj;
    @NotBlank(message = "用户名不能为空")
    String username;
    @NotBlank(message = "密码不能为空")
    String password;
    @NotNull(message = "状态不能为空")
    Boolean isValid;
    @NotNull(message = "私有状态不能为空")
    Boolean isPrivate;
}
