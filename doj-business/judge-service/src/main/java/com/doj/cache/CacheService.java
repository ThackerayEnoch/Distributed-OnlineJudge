package com.doj.cache;

import java.util.Date;

public interface CacheService {
    String getUserNickname(Long uid);
    Date getStartTime(Long contestId);
    Integer getProblemInContestDisplayId(Long contestId,Long problemId);
}
