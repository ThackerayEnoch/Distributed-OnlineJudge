package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.common.entity.JudgeCase;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface JudgeCaseMapper extends BaseMapper<JudgeCase> {
    int deleteByPrimaryKey(Integer submitId);
    @Override
    int insert(JudgeCase record);

    int insertSelective(JudgeCase record);

    JudgeCase selectByPrimaryKey(Integer submitId);

    int updateByPrimaryKeySelective(JudgeCase record);

    int updateByPrimaryKey(JudgeCase record);
}