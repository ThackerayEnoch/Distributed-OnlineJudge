package com.doj.pojo.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/3/19 22:26
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateIssueStatusDTO {
    @NotNull(message = "id不能为空")
    private Long id;
    @NotNull(message = "status不能为空")
    private Integer status;
}
