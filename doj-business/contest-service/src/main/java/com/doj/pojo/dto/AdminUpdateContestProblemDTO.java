package com.doj.pojo.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/2/18 21:37
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminUpdateContestProblemDTO {
    @NotNull(message = "id不能为空")
    private Long id;
    @NotNull(message = "problems不能为空")
    private List<AdminUpdateContestProblemEntityDTO> problems;
}
