package com.doj.service.permission.impl;

import com.doj.service.permission.ProblemPermissionService;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.enums.impl.ContestStatusEnum;
import com.doj.enums.impl.ProblemEnum;
import com.doj.exception.APIException;
import com.doj.mapper.PermissionMapper;
import com.doj.model.PermissionResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * @author ThackerayEnoch
 * @since 2025/4/30 13:49
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProblemPermissionServiceImpl implements ProblemPermissionService {

    private final PermissionMapper permissionMapper;
    private final RedissonClient redissonClient;

    /**
     * 判断题目是否已被使用
     *
     * @param problemId 题目ID
     * @return 是否已被使用
     */
    @Override
    @Cacheable(value = "problemHasUsed", key = "#problemId")
    public PermissionResult hasProblemUsed(Long problemId) {
        String lockKey = "lock:problemUsed:" + problemId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待 1 秒，锁 TTL 10 秒
            if (lock.tryLock(2, 5, TimeUnit.SECONDS)) {
                try {
                    PermissionResult result = new PermissionResult();
                    Set<Long> ids = permissionMapper.hasProblemUsed(problemId);
                    ids.removeIf(id -> id.equals(-1L));
                    if (!ids.isEmpty()) {
                        result.setData(ids);
                        result.setHasAccess(false);
                        result.setException(new APIException(ContestStatusEnum.CONTEST_PROBLEM_USED));
                        return result;
                    }
                    return result.setHasAccess(true);
                } finally {
                    lock.unlock();
                }
            } else {
                log.warn("获取题目使用状态锁失败: problemId={}", problemId);
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取题目使用状态锁失败: problemId=" + problemId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("获取题目使用状态锁时被中断: problemId={}", problemId, e);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取题目使用状态锁时被中断: problemId=" + problemId);
        }
    }

    /**
     * 判断用户是否有题目管理员权限
     *
     * @param userId    用户ID
     * @param problemId 题目ID
     * @return 是否有管理员权限
     */
    @Override
    @Cacheable(value = "problemAdminAccess", key = "#problemId + '_' + #userId")
    public PermissionResult hasProblemAdminAccess(Long userId, Long problemId) {
        String lockKey = "lock:problemAdminAccess:" + problemId + ":" + userId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待 1 秒，锁 TTL 10 秒
            if (lock.tryLock(2, 5, TimeUnit.SECONDS)) {
                try {
                    PermissionResult result = new PermissionResult();
                    if (!permissionMapper.isCreator(userId, problemId)) {
                        result.setHasAccess(false);
                        result.setException(new APIException(ProblemEnum.PROBLEM_ACCESS_DENIED));
                        return result;
                    }
                    return result.setHasAccess(true);
                } finally {
                    lock.unlock();
                }
            } else {
                log.warn("获取题目管理员权限锁失败: problemId={}, userId={}", problemId, userId);
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取题目管理员权限锁失败: problemId=" + problemId + ", userId=" + userId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("获取题目管理员权限锁时被中断: problemId={}, userId={}", problemId, userId, e);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取题目管理员权限锁时被中断: problemId=" + problemId + ", userId=" + userId);
        }
    }

    @Override
    @Cacheable(value = "hasProblemHide", key = "#problemId")
    public PermissionResult hasProblemHide(Long problemId) {
        String lockKey = "lock:hasProblemHide:" + problemId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待 1 秒，锁 TTL 10 秒
            if (lock.tryLock(2, 5, TimeUnit.SECONDS)) {
                try {
                    PermissionResult result = new PermissionResult();
                    if (!permissionMapper.isProblemVisible(problemId)) {
                        result.setHasAccess(false);
                        result.setException(new APIException(ProblemEnum.PROBLEM_NOT_FOUND));
                        return result;
                    }
                    return result.setHasAccess(true);
                } finally {
                    lock.unlock();
                }
            } else {
                log.warn("获取题目是否隐藏锁失败: problemId={}}", problemId);
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取题目是否隐藏锁失败: problemId=" + problemId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("获取题目是否隐藏锁时被中断: problemId={}", problemId, e);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取题目是否隐藏锁时被中断: problemId=" + problemId);
        }
    }

    @Override
    @Cacheable(value = "hasProblemInContest", key = "#contestId + '_' + #problemId")
    public PermissionResult hasProblemInContest(Long problemId, Long contestId) {
        String lockKey = "lock:hasProblemInContest:" + contestId + ":" + problemId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待 1 秒，锁 TTL 10 秒
            if (lock.tryLock(2, 5, TimeUnit.SECONDS)) {
                try {
                    PermissionResult result = new PermissionResult();
                    if (!permissionMapper.hasProblemInContest(problemId, contestId)) {
                        result.setHasAccess(false);
                        result.setException(new APIException(ProblemEnum.PROBLEM_NOT_IN_CONTEST));
                        return result;
                    }
                    return result.setHasAccess(true);
                } finally {
                    lock.unlock();
                }
            } else {
                log.warn("获取题目是否在比赛中锁失败: problemId={}, contestId={}}", problemId, contestId);
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取题目是否在比赛中锁失败: problemId=" + problemId + ", contestId=" + contestId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("获取题目是否在比赛中锁时被中断: problemId={}, contestId={}}", problemId, contestId, e);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取题目是否在比赛中锁时被中断: problemId=" + problemId + ", contestId=" + contestId);
        }
    }
}
