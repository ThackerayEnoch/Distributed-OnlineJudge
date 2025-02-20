package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.ContestRecord;
import com.doj.pojo.bo.AdminContestProblemStatusBO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ContestRecordMapper extends BaseMapper<ContestRecord> {
    List<AdminContestProblemStatusBO> getContestProblemStatus(Long contestId);
}