package com.doj.Service.permission.impl;

import com.doj.Service.permission.PermExtraCacheService;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.PermissionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/17 14:34
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PermExtraCacheServiceImpl implements PermExtraCacheService {
    private final PermissionMapper permissionMapper;
    private final RedissonClient redissonClient;
    @Override
    @Cacheable(value = "contestStartTime", key = "#contestId")
    public Date getContestStartTime(Long contestId) {
        String lockKey = "lock:contestStartTime:" + contestId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待 1 秒，锁 TTL 10 秒
            if (lock.tryLock(5, 10, TimeUnit.SECONDS)) {
                try {
                    return permissionMapper.loadContestTime(contestId);
                } finally {
                    lock.unlock();
                }
            } else {
                log.warn("获取比赛开始时间锁失败，可能存在并发问题: contestId={}", contestId);
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取比赛开始时间锁失败，可能存在并发问题: contestId=" + contestId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("获取比赛开始时间锁时被中断: contestId={}", contestId, e);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取比赛开始时间锁时被中断: contestId=" + contestId);
        }
    }
}
