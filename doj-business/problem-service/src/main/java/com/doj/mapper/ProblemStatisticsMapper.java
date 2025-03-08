package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.ProblemStatistics;
import com.doj.pojo.bo.ProblemStatBO;

/**
 * @author ThackerayEnoch
 */
public interface ProblemStatisticsMapper extends BaseMapper<ProblemStatistics> {
    ProblemStatBO getProblemStat(Long problemId,Long userId);
    ProblemStatBO getContestProblemStat(Long problemId, Long contestId,Long userId);
}