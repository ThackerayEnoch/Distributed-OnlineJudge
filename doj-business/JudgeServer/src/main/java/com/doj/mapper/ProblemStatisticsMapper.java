package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.common.entity.ProblemStatistics;
import com.doj.util.Constants;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.Date;
import java.util.Map;

@Mapper
public interface ProblemStatisticsMapper extends BaseMapper<ProblemStatistics> {
    @Update("INSERT INTO problem_statistics (problem_id, submission_count, ac_count, wa_count, tle_count, mle_count, re_count, ce_count, update_time) " +
            "VALUES (#{pid}, 1, " +
            "CASE WHEN #{status} = 0 THEN 1 ELSE 0 END, " +
            "CASE WHEN #{status} = -1 THEN 1 ELSE 0 END, " +
            "CASE WHEN #{status} = 1 THEN 1 ELSE 0 END, " +
            "CASE WHEN #{status} = 2 THEN 1 ELSE 0 END, " +
            "CASE WHEN #{status} = 3 THEN 1 ELSE 0 END, " +
            "CASE WHEN #{status} = -2 THEN 1 ELSE 0 END, " +
            "#{now}) " +
            "ON DUPLICATE KEY UPDATE " +
            "submission_count = submission_count + 1, " +
            "ac_count = ac_count + CASE WHEN #{status} = 0 THEN 1 ELSE 0 END, " +
            "wa_count = wa_count + CASE WHEN #{status} = -1 THEN 1 ELSE 0 END, " +
            "tle_count = tle_count + CASE WHEN #{status} = 1 THEN 1 ELSE 0 END, " +
            "mle_count = mle_count + CASE WHEN #{status} = 2 THEN 1 ELSE 0 END, " +
            "re_count = re_count + CASE WHEN #{status} = 3 THEN 1 ELSE 0 END, " +
            "ce_count = ce_count + CASE WHEN #{status} = -2 THEN 1 ELSE 0 END, " +
            "update_time = #{now}")
    void incrementStatistics(@Param("pid") Long pid,
                            @Param("status") Integer status,
                            @Param("now") Date now);


}