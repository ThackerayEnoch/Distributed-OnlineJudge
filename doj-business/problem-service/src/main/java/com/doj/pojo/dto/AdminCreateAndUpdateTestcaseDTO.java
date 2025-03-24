package com.doj.pojo.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 创建和更新测试点DTO
 * @author ThackerayEnoch
 * @since 2025/2/12 20:48
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminCreateAndUpdateTestcaseDTO {
    private Long pid;
    private String input;
    @NotEmpty(message = "输出不能为空")
    private String output;
    private Integer score;
    private Integer subtask;
}
