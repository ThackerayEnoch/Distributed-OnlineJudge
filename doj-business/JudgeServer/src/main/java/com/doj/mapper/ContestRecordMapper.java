package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.common.entity.ContestRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ContestRecordMapper extends BaseMapper<ContestRecord> {
    int deleteByPrimaryKey(Integer id);
    @Override
    int insert(ContestRecord record);

    int insertSelective(ContestRecord record);

    ContestRecord selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(ContestRecord record);

    int updateByPrimaryKey(ContestRecord record);
}