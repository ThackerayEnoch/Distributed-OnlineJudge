package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.ContestLanguage;

import java.util.List;

public interface ContestLanguageMapper extends BaseMapper<ContestLanguage> {
    List<Integer> getContestLanguageIdsByContestId(Long contestId);
}