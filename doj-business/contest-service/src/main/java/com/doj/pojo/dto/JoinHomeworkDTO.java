package com.doj.pojo.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/3/26 13:19
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JoinHomeworkDTO {
    @NotNull(message = "作业ID不能为空")
    private Long contestId;
    private String password;
}
