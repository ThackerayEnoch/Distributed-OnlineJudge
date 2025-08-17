package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.ContestRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ContestRecordMapper extends BaseMapper<com.doj.domain.ContestRecord> {
    Boolean getContestUserStat(@Param("contestId")Long contestId, @Param("problemId")Long problemId, @Param("uid")Long uid);
}