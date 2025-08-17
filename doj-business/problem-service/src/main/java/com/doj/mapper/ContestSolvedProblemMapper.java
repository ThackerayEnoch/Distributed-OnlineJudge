package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.ContestSolvedProblem;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
@Mapper
public interface ContestSolvedProblemMapper extends BaseMapper<ContestSolvedProblem> {
    int updateBatch(@Param("list") List<ContestSolvedProblem> list);
}