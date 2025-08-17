package com.doj.pojo.dao.impl;

import com.alibaba.druid.pool.DruidDataSource;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doj.domain.Contest;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.ContestMapper;
import com.doj.pojo.dao.ContestCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/16 06:52
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ContestCacheServiceImpl implements ContestCacheService {

    private final ContestMapper contestMapper;
    private final RedissonClient redissonClient;

    @Override
    @Cacheable(value = "contestSummary", key = "#contestId")
    public Contest getContestSummaryCache(Long contestId) {
        if (contestId == null) {
            return null;
        }
        String lockKey = "lock:contestSummary:" + contestId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁
            if (lock.tryLock(5, 10, TimeUnit.SECONDS)) {
                try {
                    // 直接依赖 @Cacheable，Spring Cache 会先检查缓存
                    // 如果缓存未命中，执行数据库查询
                    return contestMapper.selectOne(new LambdaQueryWrapper<Contest>()
                            .eq(Contest::getId, contestId)
                            .select(Contest::getId, Contest::getUid, Contest::getType, Contest::getAuth,
                                    Contest::getPassword, Contest::getStartTime, Contest::getEndTime, Contest::getVisible,
                                    Contest::getDuplicateCheck, Contest::getOpenCaseResult, Contest::getCodeShare));
                } finally {
                    lock.unlock();
                }
            } else {
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取contestSummary锁失败: " + contestId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("contestSummaryCache线程被意外中断: {}", contestId, e);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "contestSummaryCache线程被意外中断: " + contestId);
        }
    }
}
