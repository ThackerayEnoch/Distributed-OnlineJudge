package com.doj.service.manager;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/27 21:40
 */
@Slf4j
@Component
public class ProblemRedisCacheManager extends BaseRedisCacheManager {
    public ProblemRedisCacheManager(RedisTemplate<String, Object> redisTemplate) {
        super(redisTemplate);
    }

    public void clearAllProblemCacheOnUpdate(Long problemId) {
        clearProblemInfoCache(problemId);
        clearProblemAccessCache(problemId);
        clearProblemHasUsed(problemId);
        clearProblemTags(problemId);
        clearProblemLanguageCache(problemId);
        clearProblemTagCache(problemId);
        clearSearchProblemCache();
        clearProblemJudgeCache(problemId);
    }

    public void clearProblemLanguageCache(Long problemId) {
        deleteCacheByPattern("contestAndProblemLanguagesCache:*:*:" + problemId);
    }

    public void clearProblemAccessCache(Long problemId) {
        deleteCacheByPattern("problemAccess:*:" + problemId + "_*");
        deleteAllCacheByTopKey("problemAdminAccess:*:" + problemId + "_*");
    }

    public void clearProblemHasUsed(Long problemId) {
        deleteCacheByPattern("problemHasUsed:*:" + problemId);
    }

    public void clearProblemTags(Long problemId) {
        deleteCacheByPattern("problemTags:*:" + problemId);
    }

    public void clearProblemInfoCache(Long problemId) {
        deleteCacheByPattern("getProblemByIdCache:*:" + problemId + ":*");
        deleteAllCacheByTopKey("problemCache:*:" + problemId);
        deleteCacheByPattern("problemTags::" + problemId);
    }

    public void clearSearchProblemCache() {
        deleteAllCacheByTopKey("searchProblemListStaticInfoCache:*");
        deleteAllCacheByTopKey("problemsCountCache");
    }

    //Tag Cache
    public void clearAllTagCache() {
        deleteAllCacheByTopKey("allTags*");
        deleteCacheByPattern("problemTags::*");
    }

    public void clearProblemTagCache(Long tagId) {
        deleteCacheByPattern("problemTags:*:" + tagId);
    }

    public void clearProblemJudgeCache(Long problemId) {
        deleteCacheByPattern("problemJudgeInfo::" + problemId + "*");
    }
}
