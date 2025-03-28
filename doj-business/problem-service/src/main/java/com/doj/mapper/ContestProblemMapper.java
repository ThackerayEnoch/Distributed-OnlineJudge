package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.ContestProblem;

public interface ContestProblemMapper extends BaseMapper<ContestProblem> {
    boolean isUsed(Long problemId);
}