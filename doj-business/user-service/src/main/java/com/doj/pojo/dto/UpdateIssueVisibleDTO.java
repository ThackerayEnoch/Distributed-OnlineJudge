package com.doj.pojo.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/3/19 22:26
 */
@Data
@AllArgsConstructor
@NotNull
public class UpdateIssueVisibleDTO {
    @NotNull(message = "id不能为空")
    private Long id;
    @NotNull(message = "visible不能为空")
    private Boolean visible;
}
