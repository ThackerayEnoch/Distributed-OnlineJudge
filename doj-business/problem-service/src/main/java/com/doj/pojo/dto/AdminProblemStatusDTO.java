package com.doj.pojo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *
 * @author ThackerayEnoch
 * @since 2025/2/7 13:37
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdminProblemStatusDTO {
    @NotNull(message = "题目ID不能为空")
    @Min(value = 1000, message = "题目ID必须大于等于1000")
    private Integer status;
}
