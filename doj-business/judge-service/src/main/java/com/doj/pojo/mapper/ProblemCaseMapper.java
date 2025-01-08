package com.doj.pojo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.pojo.domain.ProblemCase;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProblemCaseMapper extends BaseMapper<ProblemCase> {
}