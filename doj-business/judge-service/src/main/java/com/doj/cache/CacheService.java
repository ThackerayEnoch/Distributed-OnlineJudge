package com.doj.cache;

import com.doj.pojo.domain.Contest;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.Date;

public interface CacheService {
    String getUserNickname(Long uid);
    Contest getContestTime(Long contestId);
    Integer getProblemInContestDisplayId(Long contestId,Long problemId);

    String getProblemDisplayId( Long pid);
    Boolean hasRemoteJudgeAccount(String oj);
}
