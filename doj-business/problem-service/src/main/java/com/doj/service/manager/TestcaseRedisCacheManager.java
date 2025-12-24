package com.doj.service.manager;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

/**
 * @author ThackerayEnoch
 * @since  2025/12/24 10:30
 */
@Slf4j
@Component
public class TestcaseRedisCacheManager extends BaseRedisCacheManager {
    public TestcaseRedisCacheManager(RedisTemplate<String, Object> redisTemplate) {
        super(redisTemplate);
    }
    public void clearTestcaseInfoCache(Long problemId) {
        deleteCacheByPattern("testCaseInfo::" + problemId+"*");
        deleteCacheByPattern("problemJudgeInfo::" + problemId+"*");
    }
}
