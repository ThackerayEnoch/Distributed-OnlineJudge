package com.doj.pojo.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author ThackerayEnoch
 * @since 2025/2/4 11:49
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddRoleUserDTO {
    @NotNull(message = "角色ID不能为空")
    private Long roleId;
    @NotNull(message = "用户名不能为空")
    private String username;
}
