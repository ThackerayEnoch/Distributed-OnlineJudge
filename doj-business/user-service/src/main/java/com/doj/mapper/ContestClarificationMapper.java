package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

public interface ContestClarificationMapper extends BaseMapper<com.doj.domain.ContestClarification> {

    List<Long> getUnreadClarificationIdsByContestId(Long contestId,Long userId);
}