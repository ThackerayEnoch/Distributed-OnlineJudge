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
 * @since 2025/3/6 21:44
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RejudgeDTO {
    @NotBlank(message = "重判类型不能为空")
    private String type;
    private Long problemId;
    private Long contestId;
    private Long submitId;
}
