package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.common.entity.Problem;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProblemMapper extends BaseMapper<Problem> {
    int deleteByPrimaryKey(Long id);
    @Override
    int insert(Problem record);

    int insertSelective(Problem record);

    int updateByPrimaryKeySelective(Problem record);

    int updateByPrimaryKey(Problem record);
}