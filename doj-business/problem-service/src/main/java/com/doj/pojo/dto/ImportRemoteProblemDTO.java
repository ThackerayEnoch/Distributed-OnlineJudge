package com.doj.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/14 22:31
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportRemoteProblemDTO {
    @NotBlank(message = "OJ名称不能为空")
    String ojName;
    @NotBlank(message = "题目ID不能为空")
    String problemId;
}
