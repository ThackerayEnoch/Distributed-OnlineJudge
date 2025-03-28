package com.doj.pojo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.pojo.domain.ContestProblem;
import com.doj.pojo.vo.ContestProblemVO;

import java.util.List;

public interface ContestProblemMapper extends BaseMapper<ContestProblem> {
    List<ContestProblemVO> getContestProblem(Long contestId);
    boolean isUsed(Long problemId);
}