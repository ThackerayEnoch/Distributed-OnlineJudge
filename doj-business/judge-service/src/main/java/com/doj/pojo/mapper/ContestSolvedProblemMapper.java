package com.doj.pojo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.pojo.domain.ContestSolvedProblem;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface ContestSolvedProblemMapper extends BaseMapper<ContestSolvedProblem> {
    int updateBatch(@Param("list") List<ContestSolvedProblem> list);
}