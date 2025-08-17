package com.doj.cache;

import com.doj.pojo.domain.Contest;

import java.util.Date;

public interface CacheService {
    String getUserNickname(Long uid);
    Contest getContestTime(Long contestId);
    Integer getProblemInContestDisplayId(Long contestId,Long problemId);
}
