package com.doj.pojo.vo.Rank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 排行榜VO
 *
 * @author ThackerayEnoch
 * @since 2025/3/9 18:32
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RankVO {
    // 总题目
    private List<RankProblem> problems;
    // 用户信息
    private List<UserProblemData> users;
    // 缓存生效时间
    Long cacheStartTime;
    Long serverTime;
}
