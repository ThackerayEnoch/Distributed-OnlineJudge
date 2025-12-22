package com.doj.pojo.vo.Rank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Rank用户题目信息
 *
 * @author ThackerayEnoch
 * @since 2025/3/9 18:40
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProblemData {
    private Long problemId;
    private Integer displayId;
    private Boolean isSolved;
    private Boolean isFirst;
    private Integer tries;
    private Integer solvedTime;
    private Long solvedSubmitId;
}
