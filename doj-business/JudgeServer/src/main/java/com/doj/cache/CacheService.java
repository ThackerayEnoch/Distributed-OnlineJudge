package com.doj.cache;

import com.doj.common.entity.Problem;

public interface CacheService {
    Problem getProblemJudgeInfo(Long problemId);
}
