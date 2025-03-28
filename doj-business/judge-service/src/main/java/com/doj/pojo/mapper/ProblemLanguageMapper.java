package com.doj.pojo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

public interface ProblemLanguageMapper extends BaseMapper<com.doj.pojo.domain.ProblemLanguage> {
    List<Integer> getProblemLanguageIdsByProblemId(Long problemId);
}