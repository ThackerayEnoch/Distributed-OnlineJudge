package com.doj.mapper;

import com.doj.domain.Judge;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface JudgeMapper {
    int deleteByPrimaryKey(Long submitId);

    int insert(Judge record);

    int insertSelective(Judge record);

    Judge selectByPrimaryKey(Long submitId);

    int updateByPrimaryKeySelective(Judge record);

    int updateByPrimaryKey(Judge record);
}