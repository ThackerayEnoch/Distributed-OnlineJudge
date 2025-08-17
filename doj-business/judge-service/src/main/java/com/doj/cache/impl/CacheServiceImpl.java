package com.doj.cache.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doj.cache.CacheService;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.exception.APIException;
import com.doj.pojo.domain.Contest;
import com.doj.pojo.domain.ContestProblem;
import com.doj.pojo.domain.UserInfo;
import com.doj.pojo.mapper.ContestMapper;
import com.doj.pojo.mapper.ContestProblemMapper;
import com.doj.pojo.mapper.UserInfoMapper;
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
 * @since 2025/8/17 15:03
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CacheServiceImpl implements CacheService {
    private final UserInfoMapper userInfoMapper;
    private final RedissonClient redissonClient;
    private final ContestMapper contestMapper;
    private final ContestProblemMapper contestProblemMapper;

    @Override
    @Cacheable(value = "getUserNickname", key = "#uid")
    public String getUserNickname(Long uid) {
        return userInfoMapper.selectOne(new LambdaQueryWrapper<UserInfo>()
                .eq(UserInfo::getId, uid)
                .select(UserInfo::getNickname)).getNickname();
    }

    @Override
    @Cacheable(value = "getContestTimeInJudge", key = "#contestId")
    public Contest getContestTime(Long contestId) {
        String lockKey = "lock:getContestTimeInJudge:" + contestId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待 1 秒，锁 TTL 10 秒
            if (lock.tryLock(5, 10, TimeUnit.SECONDS)) {
                try {
                    Contest contest = contestMapper.selectOne(new LambdaQueryWrapper<Contest>()
                            .eq(Contest::getId, contestId)
                            .select(Contest::getStartTime,Contest::getEndTime));
                    if (contest == null) {
                        log.error("未找到比赛信息: contestId={}", contestId);
                        throw new APIException(CommonStatusEnum.NOT_FOUND, "未找到比赛信息: contestId=" + contestId);
                    }
                    return contest;
                } finally {
                    lock.unlock();
                }
            } else {
                log.error("获取比赛开始时间锁失败: contestId={}", contestId);
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取比赛开始时间锁失败: contestId=" + contestId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("获取比赛开始时间锁被中断: contestId={}", contestId, e);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取比赛开始时间锁被中断: contestId=" + contestId);
        }
    }

    @Override
    public Integer getProblemInContestDisplayId(Long contestId, Long problemId) {
        String lockKey = "lock:getProblemInContestDisplayId:" + contestId + ":" + problemId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待 1 秒，锁 TTL 10 秒
            if (lock.tryLock(5, 10, TimeUnit.SECONDS)) {
                try {
                    ContestProblem contestProblem = contestProblemMapper.selectOne(new LambdaQueryWrapper<ContestProblem>()
                            .eq(ContestProblem::getContestId, contestId)
                            .eq(ContestProblem::getProblemId, problemId)
                            .select(ContestProblem::getDisplayId));
                    if (contestProblem == null) {
                        log.error("未找到比赛题目信息: contestId={}, problemId={}", contestId, problemId);
                        throw new APIException(CommonStatusEnum.NOT_FOUND, "未找到比赛题目信息: contestId=" + contestId + ", problemId=" + problemId);
                    }
                    return  contestProblem.getDisplayId();
                } finally {
                    lock.unlock();
                }
            } else {
                log.error("获取比赛题目显示ID锁失败: contestId={}, problemId={}", contestId, problemId);
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取比赛题目显示ID锁失败: contestId=" + contestId + ", problemId=" + problemId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("获取比赛题目显示ID锁被中断: contestId={}, problemId={}", contestId, problemId, e);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取比赛题目显示ID锁被中断: contestId=" + contestId + ", problemId=" + problemId);
        }
    }
}
