package com.doj.pojo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

public interface ContestLanguageMapper extends BaseMapper<com.doj.pojo.domain.ContestLanguage> {
    List<Integer> getContestLanguageIdsByContestId(Long contestId);
}