package com.doj.pojo.dao.impl;

import cn.hutool.core.lang.Pair;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.doj.annotation.RequireContestAccess;
import com.doj.annotation.RequireProblemAccess;
import com.doj.annotation.RequireProblemAdminAccess;
import com.doj.constant.ContestConstants;
import com.doj.domain.*;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.enums.impl.ContestStatusEnum;
import com.doj.enums.impl.ProblemEnum;
import com.doj.exception.APIException;
import com.doj.mapper.*;
import com.doj.pojo.bo.ProblemStatBO;
import com.doj.pojo.dao.ContestCacheService;
import com.doj.pojo.dao.ProblemCacheService;
import com.doj.pojo.vo.ProblemAndStatisticsVO;
import com.doj.pojo.vo.ProblemVO;
import com.doj.util.AuthUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author ThackerayEnoch
 * @since 2025/3/2 22:41
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProblemCacheServiceImpl implements ProblemCacheService {
    private final ProblemMapper problemMapper;
    private final ProblemLanguageMapper problemLanguageMapper;
    private final ContestLanguageMapper contestLanguageMapper;
    private final RedissonClient redissonClient;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ContestSolvedProblemMapper contestSolvedProblemMapper;
    private final ProblemStatisticsMapper problemStatisticsMapper;
    private final CacheManager cacheManager;

    @Override
    @Cacheable(value = "contestAndProblemLanguagesCache", key = "#problemId+ ':' + #contestId")
    public List<Integer> getLanguages(Long problemId, Long contestId) {
        String lockKey = "lock:contestAndProblemLanguagesCache:" + problemId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁
            if (lock.tryLock(2, 5, TimeUnit.SECONDS)) {
                try {
                    // 直接依赖 @Cacheable，Spring Cache 会先检查缓存
                    // 如果缓存未命中，执行数据库查询
                    List<Integer> contestLanguages = new ArrayList<>();
                    if (ObjectUtils.isNotEmpty(contestId) && contestId > 0) {
                        contestLanguages = contestLanguageMapper.getContestLanguageIdsByContestId(contestId);
                    }
                    List<Integer> problemLanguages = problemLanguageMapper.getProblemLanguageIdsByProblemId(problemId);
                    if (!contestLanguages.isEmpty()) {
                        problemLanguages.retainAll(contestLanguages);
                    }
                    return problemLanguages;
                } finally {
                    lock.unlock();
                }
            } else {
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取contestAndProblemLanguagesCache锁失败: " + problemId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("contestAndProblemLanguagesCache线程被异常中断: {}", problemId, e);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "contestAndProblemLanguagesCache线程被异常中断: " + problemId);
        }

    }

    @Override
    public ProblemVO getProblemCache(Long problemId) {
        // 1. 手动从缓存取
        Cache cache = cacheManager.getCache("problemCache");
        Cache.ValueWrapper wrapper = null;
        if (cache != null) {
            wrapper = cache.get(problemId);
        }
        if (wrapper != null) return (ProblemVO) wrapper.get();

        // 2. 加分布式锁
        RLock lock = redissonClient.getLock("lock:problem:" + problemId);
        try {
            if (lock.tryLock(5, 10, TimeUnit.SECONDS)) {
                try {
                    // 3. 二次检查缓存：获得锁后，可能前一个线程已经把结果存入缓存了
                    if (cache != null) {
                        wrapper = cache.get(problemId);
                    }
                    if (wrapper != null) return (ProblemVO) wrapper.get();

                    // 4. 查库并手动存入缓存
                    ProblemVO vo = problemMapper.getProblemById(problemId);
                    if (cache != null) {
                        cache.put(problemId, vo);
                    }
                    return vo;
                } finally {
                    lock.unlock();
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("getProblemCache线程被异常中断: {}", problemId, e);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "getProblemCache线程被异常中断: " + problemId);
        }
        return null;
    }


    @Override
    @RequireProblemAdminAccess(problemId = "#id")
    public void adminProblemAccessCheck(Long id) {
        // 使用切面进行权限校验
    }

    @Override
    public ProblemStatBO getStatisticsCache(Long problemId, Long contestId) {
        String cacheKey = "statisticsCache:" + contestId + ":" + problemId;
        String lockKey = "lock:statisticsCache:" + contestId + ":" + problemId;
        ProblemStatBO cachedStat = (ProblemStatBO) redisTemplate.opsForValue().get(cacheKey);
        if (cachedStat != null) {
            return cachedStat;
        }
        // 缓存未命中，获取分布式锁
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待 1 秒，锁 TTL 10 秒
            if (lock.tryLock(2, 5, TimeUnit.SECONDS)) {
                try {
                    // 再次检查缓存（双检锁）
                    cachedStat = (ProblemStatBO) redisTemplate.opsForValue().get(cacheKey);
                    if (cachedStat != null) {
                        return cachedStat;
                    }
                    cachedStat = ProblemStatBO.builder()
                            .totalSubmission(0)
                            .solvedCount(0)
                            .isSolved(null)
                            .score(0)
                            .build();
                    if (contestId != null && contestId > 0) {
                        ContestSolvedProblem contestSolvedProblem = contestSolvedProblemMapper.selectOne(new LambdaQueryWrapper<ContestSolvedProblem>()
                                .eq(ContestSolvedProblem::getContestId, contestId)
                                .eq(ContestSolvedProblem::getProblemId, problemId));
                        if (contestSolvedProblem != null) {
                            cachedStat.setTotalSubmission(contestSolvedProblem.getTotal());
                            cachedStat.setSolvedCount(contestSolvedProblem.getSolved());
                        }
                    } else {
                        ProblemStatistics statistics = problemStatisticsMapper.selectOne(new LambdaQueryWrapper<ProblemStatistics>()
                                .eq(ProblemStatistics::getProblemId, problemId)
                                .select(ProblemStatistics::getSubmissionCount, ProblemStatistics::getAcCount));
                        if (statistics != null) {
                            cachedStat.setTotalSubmission(statistics.getSubmissionCount());
                            cachedStat.setSolvedCount(statistics.getAcCount());
                        }
                    }
                    // 写入缓存，设置 5 秒 TTL
                    redisTemplate.opsForValue().set(cacheKey, cachedStat, 5, TimeUnit.SECONDS);
                    return cachedStat;
                } finally {
                    lock.unlock();
                }
            } else {
                log.error("获取StatisticsCache锁失败: contestId={}, problemId={}", contestId, problemId);
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取StatisticsCache锁失败: contestId=" + contestId + ", problemId=" + problemId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("StatisticsCache线程被意外中断: contestId={}, problemId={}", contestId, problemId);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "StatisticsCache线程被意外中断: contestId=" + contestId + ", problemId=" + problemId);
        }
    }

    @Override
    @Cacheable(value = "searchProblemListStaticInfoCache", key = "(#content != null ? #content : '')")
    public List<ProblemAndStatisticsVO> loadSearchProblemListStaticInfo(String content) {
        String lockKey = "lock:searchProblemListStaticInfo:" + (content != null ? content : "");
        // 缓存未命中，获取分布式锁
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待 1 秒，锁 TTL 10 秒
            if (lock.tryLock(2, 5, TimeUnit.SECONDS)) {
                try {
                    // 拉取数据
                    return problemMapper.loadSearchProblemStaticInfo(content);
                } finally {
                    lock.unlock();
                }
            } else {
                log.error("获取searchProblemListStaticInfo锁失败: content={}", content);
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取searchProblemListStaticInfo锁失败: content=" + content);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("searchProblemListStaticInfo线程被意外中断: content={}", content);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "searchProblemListStaticInfo线程被意外中断: content=" + content);
        }
    }
}
