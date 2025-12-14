package com.doj.service.permission.impl;

import com.doj.service.permission.ContestPermissionService;
import com.doj.service.permission.PermExtraCacheService;
import com.doj.domain.PermContest;
import com.doj.domain.PermUser;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.enums.impl.ContestStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.PermissionMapper;
import com.doj.model.PermissionResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * @author ThackerayEnoch
 * @since 2025/4/30 09:24
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ContestPermissionServiceImpl implements ContestPermissionService {

    private final PermissionMapper permissionMapper;

    private final RedissonClient redissonClient;
    private final PermExtraCacheService permExtraCacheService;

    /**
     * 判断用户是否有比赛访问权限
     *
     * @param userId    用户ID
     * @param contestId 比赛ID
     * @return 是否有访问权限
     */
    @Override
    @Cacheable(value = "contestAccessPerm", key = "#contestId + ':' + #userId")
    public PermissionResult hasContestAccess(Long userId, Long contestId) {
        String lockKey = "lock:contestAccess:" + contestId + ":" + userId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待 2 秒，锁 TTL 5 秒
            if (lock.tryLock(2, 5, TimeUnit.SECONDS)) {
                try {
                    PermissionResult result = new PermissionResult();
                    if (ObjectUtils.isEmpty(userId) || ObjectUtils.isEmpty(contestId)) {
                        return result.setException(new APIException(CommonStatusEnum.BAD_REQUEST, "参数不可为空!"));
                    }
                    PermUser user = permissionMapper.loadUserAccess(userId, contestId);
                    result.setHasAccess(user.hasAccess());
                    if (!user.hasAccess()) {
                        result.setException(new APIException(ContestStatusEnum.CONTEST_ACCESS_DENIED, "禁止访问!"));
                    }
                    return result;
                } finally {
                    lock.unlock();
                }
            } else {
                log.error("获取contestAccess锁超时: contestId={}, userId={}", contestId, userId);
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取contestAccess锁超时: contestId=" + contestId + ", userId=" + userId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("获取contestAccess锁被中断: contestId={}, userId={}", contestId, userId, e);
            return new PermissionResult().setException(new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取contestAccess锁被中断: contestId=" + contestId + ", userId=" + userId));
        }
    }

    /**
     * 判断用户是否有比赛管理员权限
     *
     * @param userId    用户ID
     * @param contestId 比赛ID
     * @return 是否有管理员权限
     */
    @Override
    @Cacheable(value = "contestCreatorOrCollaboratorPerm", key = "#contestId + '_' + #userId")
    public PermissionResult isContestCreatorOrCollaborator(Long userId, Long contestId) {
        String lockKey = "lock:contestCreatorOrCollaboratorPerm:" + contestId + ":" + userId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待 2 秒，锁 TTL 5 秒
            if (lock.tryLock(2, 5, TimeUnit.SECONDS)) {
                try {
                    PermissionResult result = new PermissionResult();
                    if (ObjectUtils.isEmpty(userId) || ObjectUtils.isEmpty(contestId)) {
                        return result.setException(new APIException(CommonStatusEnum.BAD_REQUEST, "参数不可为空!"));
                    }
                    Boolean f = permissionMapper.isCreatorOrCollaboratorPerm(contestId, userId);
                    if (f == null) {
                        result.setHasAccess(false);
                        result.setException(new APIException(ContestStatusEnum.CONTEST_NOT_EXIST, "比赛不存在!"));
                    }
                    if (Boolean.FALSE.equals(f)) {
                        result.setHasAccess(false);
                        result.setException(new APIException(ContestStatusEnum.CONTEST_ACCESS_DENIED, "禁止访问!"));
                        return result;
                    }
                    return result.setHasAccess(true);
                } finally {
                    lock.unlock();
                }
            } else {
                log.error("获取isContestCreatorOrCollaborator锁超时: contestId={}, userId={}", contestId, userId);
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取isContestCreatorOrCollaborator锁超时: contestId=" + contestId + ", userId=" + userId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("获取isContestCreatorOrCollaborator锁被中断: contestId={}, userId={}", contestId, userId, e);
            return new PermissionResult().setException(new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取isContestCreatorOrCollaborators锁被中断: contestId=" + contestId + ", userId=" + userId));
        }
    }

    /**
     * 判断比赛是否在比赛时间内
     *
     * @param contestId 比赛ID
     * @return 是否在比赛时间内
     */
    @Override
    public PermissionResult isContestTimeAccessible(Long contestId) {
        PermissionResult result = new PermissionResult();
        if (ObjectUtils.isEmpty(contestId)) {
            return result.setException(new APIException(CommonStatusEnum.BAD_REQUEST, "参数不可为空!"));
        }
        Date startTime = permExtraCacheService.getContestStartTime(contestId);
        if (ObjectUtils.isEmpty(startTime)) {
            result.setHasAccess(false);
            result.setException(new APIException(ContestStatusEnum.CONTEST_NOT_EXIST));
            return result;
        }
        if (startTime.after(new Date())) {
            result.setHasAccess(false);
            result.setException(new APIException(ContestStatusEnum.CONTEST_NOT_START));
            return result;
        }
        return result.setHasAccess(true);
    }

    /**
     * 判断比赛被设置为是否可访问(公开隐藏)
     *
     * @param contestId 比赛ID
     * @return 是否可访问
     */
    @Override
    @Cacheable(value = "contestIsHide", key = "#contestId")
    public PermissionResult isContestHide(Long contestId) {
        String lockKey = "lock:contestIsHide:" + contestId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待 2 秒，锁 TTL 5 秒
            if (lock.tryLock(2, 5, TimeUnit.SECONDS)) {
                try {
                    PermissionResult result = new PermissionResult();
                    if (ObjectUtils.isEmpty(contestId)) {
                        return result.setException(new APIException(CommonStatusEnum.BAD_REQUEST, "参数不可为空!"));
                    }
                    PermContest contest = permissionMapper.loadContestAccess(contestId);
                    if (ObjectUtils.isEmpty(contest) || contest.getVisible() != 1) {
                        result.setHasAccess(false);
                        result.setException(new APIException(ContestStatusEnum.CONTEST_NOT_EXIST));
                        return result;
                    }
                    return result.setHasAccess(true);
                } finally {
                    lock.unlock();
                }
            } else {
                log.error("获取isContestHide锁超时: contestId={}", contestId);
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取isContestHide锁超时: contestId=" + contestId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("获取isContestHide锁被中断: contestId={}", contestId, e);
            return new PermissionResult().setException(new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取isContestHide锁被中断: contestId=" + contestId));
        }
    }
}
