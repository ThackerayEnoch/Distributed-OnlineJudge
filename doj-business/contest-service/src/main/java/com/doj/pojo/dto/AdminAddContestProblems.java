package com.doj.pojo.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;
/**
 * @author ThackerayEnoch
 * @since 2025/2/18 14:00
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminAddContestProblems {
    @NotNull
    private Long id;
    @NotEmpty(message = "题目列表不能为空")
    private List<Long> problems;
}
