package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.common.entity.ProblemStatistics;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProblemStatisticsMapper extends BaseMapper<ProblemStatistics> {
    int deleteByPrimaryKey(Integer id);
    @Override
    int insert(ProblemStatistics record);

    int insertSelective(ProblemStatistics record);

    ProblemStatistics selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(ProblemStatistics record);

    int updateByPrimaryKey(ProblemStatistics record);
}