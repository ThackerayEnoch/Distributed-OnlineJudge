package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.ProblemLanguage;

import java.util.List;

public interface ProblemLanguageMapper extends BaseMapper<ProblemLanguage> {

    List<Integer> getProblemLanguageIdsByProblemId(Long problemId);
}