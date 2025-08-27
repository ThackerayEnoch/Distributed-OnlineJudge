package com.doj.service.manager;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/26 21:44
 */
@Slf4j
@Component
public class ContestRedisCacheManager extends BaseRedisCacheManager {

    public ContestRedisCacheManager(RedisTemplate<String, Object> redisTemplate) {
        super(redisTemplate);
    }
    public void clearContestCacheOnUpdate(Long contestId){
        clearContestLanguageCache(contestId);
        clearContestAccessCache(contestId);
        clearContestProblemCache(contestId);
        clearContestStartTime(contestId);
        clearContestUserInfo(contestId);
        clearContestIsHideCache(contestId);
        clearCreatorOrCollaboratorCache(contestId);
        clearContestInfo(contestId);
        clearAllSearchContestCache();
    }
    public void clearContestLanguageCache(Long contestId) {
        deleteCacheByPattern("contestAndProblemLanguagesCache:*:" + contestId+":*");
    }
    public void clearContestAccessCache(Long contestId) {
        deleteCacheByPattern("contestAccessPerm:*:" + contestId + ":*");
    }
    public void clearContestProblemCache(Long contestId) {
        deleteCacheByPattern("contestProblem:*:" + contestId);
        deleteCacheByPattern("contestProblemsStatic:*:" + contestId);
    }
    public void clearContestStartTime(Long contestId) {
        deleteCacheByPattern("contestStartTime:*:" + contestId);
    }
    public void clearContestUserInfo(Long contestId){
        deleteCacheByPattern("contestUserInfo:*:" + contestId);
    }
    public void clearContestIsHideCache(Long contestId) {
        deleteCacheByPattern("contestIsHide:*:" + contestId);
    }
    public void clearCreatorOrCollaboratorCache(Long contestId) {
        deleteCacheByPattern("contestCreatorOrCollaboratorPerm:*:" + contestId + "_*");
    }
    public void clearContestInfo(Long contestId) {
        deleteCacheByPattern("contestInfo:*:" + contestId);
        deleteCacheByPattern("contestStaticSimpleInfoCache:*:"+contestId);
    }

    public void clearAllSearchContestCache() {
        deleteAllCacheByTopKey("searchContestListStatic");
        deleteAllCacheByTopKey("searchContestListUserData");
    }
}
