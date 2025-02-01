package com.doj.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/1/31 20:56
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddPermDTO {
    @NotBlank(message = "权限项名称不能为空")
    private String name;
    @NotBlank(message = "权限字符串不能为空")
    private String perm;
    @NotBlank(message = "权限类别不能为空")
    private Object type;
    @NotNull(message = "权限状态不能为空")
    private Boolean status;
    private String description;
    private Long parentId;
}
