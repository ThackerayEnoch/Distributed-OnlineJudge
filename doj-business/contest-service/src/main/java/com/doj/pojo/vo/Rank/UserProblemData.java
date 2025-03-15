package com.doj.pojo.vo.Rank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 用户解题数据
 * @author ThackerayEnoch
 * @since 2025/3/9 18:37
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProblemData {
    private String username;
    private String nickname;
    private Long userId;
    private Integer solvedCount;
    private Integer totalPenalty;
    private List<ProblemData> problems;
}
