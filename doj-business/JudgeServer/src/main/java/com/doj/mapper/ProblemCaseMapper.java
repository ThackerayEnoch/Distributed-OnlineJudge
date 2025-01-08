package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.common.entity.ProblemCase;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProblemCaseMapper extends BaseMapper<ProblemCase> {
    int deleteByPrimaryKey(Integer id);
    @Override
    int insert(ProblemCase record);

    int insertSelective(ProblemCase record);

    ProblemCase selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(ProblemCase record);

    int updateByPrimaryKey(ProblemCase record);
}