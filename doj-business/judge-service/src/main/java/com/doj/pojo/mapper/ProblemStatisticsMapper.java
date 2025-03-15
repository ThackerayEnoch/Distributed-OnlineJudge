package com.doj.pojo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.pojo.domain.ProblemStatistics;
import com.doj.pojo.dto.ProblemStatisticsDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface ProblemStatisticsMapper extends BaseMapper<ProblemStatistics> {
    void rejudgeUpdateProblemStatistics(@Param("dto") ProblemStatisticsDTO statusCounts);
}