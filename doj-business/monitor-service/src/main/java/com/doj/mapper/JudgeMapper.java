package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.Judge;
import com.doj.pojo.bo.JudgeLanguageMetricsBO;
import org.apache.ibatis.annotations.Param;


/**
 * @author ThackerayEnoch
 */
public interface JudgeMapper extends BaseMapper<Judge> {
    JudgeLanguageMetricsBO getJudgeMetrics(@Param("startTime") String startTime, @Param("endTime") String endTime);
}