package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.common.entity.Judge;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface JudgeMapper extends BaseMapper<Judge> {
    int deleteByPrimaryKey(Long submitId);
    @Override
    int insert(Judge record);

    int insertSelective(Judge record);

    Judge selectByPrimaryKey(Long submitId);

    int updateByPrimaryKeySelective(Judge record);

    int updateByPrimaryKey(Judge record);
}