package com.doj.pojo.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 添加角色权限DTO
 * @author ThackerayEnoch
 * @since 2025/2/3 19:43
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AddRolePermDTO {
    @NotNull(message = "角色ID不能为空")
    private Long roleId;
    @NotEmpty(message = "权限ID不能为空")
    private List<Long> permIds;
}
