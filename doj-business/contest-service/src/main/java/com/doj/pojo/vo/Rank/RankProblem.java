package com.doj.pojo.vo.Rank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 排行榜题目VO
 * @author ThackerayEnoch
 * @since 2025/3/9 18:35
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RankProblem {
    private Long problemId;
    private Integer displayId;
}
