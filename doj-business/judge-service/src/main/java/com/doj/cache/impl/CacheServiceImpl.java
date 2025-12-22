package com.doj.cache.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doj.cache.CacheService;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.exception.APIException;
import com.doj.pojo.domain.Contest;
import com.doj.pojo.domain.ContestProblem;
import com.doj.pojo.domain.Problem;
import com.doj.pojo.domain.UserInfo;
import com.doj.pojo.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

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
    private final ProblemMapper problemMapper;
    private final ContestProblemMapper contestProblemMapper;
    private final RemoteJudgeAccountMapper remoteJudgeAccountMapper;
    private final RabbitTemplate rabbitTemplate;
    private final RedisTemplate<String, Object> redisTemplate;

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
                            .select(Contest::getStartTime, Contest::getEndTime));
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
    @Cacheable(value = "getProblemInContestDisplayId", key = "#contestId + ':' + #problemId")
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
                    return contestProblem.getDisplayId();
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

    @Override
    @Cacheable(value = "hasRemoteJudgeAccount", key = "#oj")
    public Boolean hasRemoteJudgeAccount(String oj) {
        String lockKey = "lock:hasRemoteJudgeAccount:" + oj;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待 1 秒，锁 TTL 10 秒
            if (lock.tryLock(2, 5, TimeUnit.SECONDS)) {
                try {
                    return remoteJudgeAccountMapper.hasAccount(oj);
                } finally {
                    lock.unlock();
                }
            } else {
                log.error("获取远程OJ账户锁失败: oj={}", oj);
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取远程OJ账户锁失败: oj=" + oj);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("获取远程OJ账户锁被中断: oj={}", oj, e);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取远程OJ账户锁被中断: oj=" + oj);
        }
    }

    @Override
    @Cacheable(value = "getProblemSimpleStaticInfo", key = "#pid")
    public Problem getProblemSimpleStaticInfo(Long pid) {
        String lockKey = "lock:getProblemSimpleStaticInfo:" + pid;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待 1 秒，锁 TTL 10 秒
            if (lock.tryLock(2, 5, TimeUnit.SECONDS)) {
                try {
                    Problem problem = problemMapper.selectOne(new LambdaQueryWrapper<Problem>()
                            .eq(Problem::getId, pid)
                            .select(Problem::getDisplayId,Problem::getCodeShare));
                    if (problem == null) {
                        log.error("未找到题目显示ID: pid={}", pid);
                        throw new APIException(CommonStatusEnum.NOT_FOUND, "未找到题目显示ID: pid=" + pid);
                    }
                    return problem;
                } finally {
                    lock.unlock();
                }
            } else {
                log.error("获取题目显示ID锁失败: pid={}", pid);
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取题目显示ID锁失败: pid=" + pid);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("获取题目显示ID锁被中断: pid={}", pid, e);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取题目显示ID锁被中断: pid=" + pid);
        }
    }

    @Override
    public Long getJudgeQueueSize() {
        String queueName = "JudgeTaskQueue"; // 或从配置注入
        String cacheKey = "judge:queue:size:" + queueName;
        String lockKey = "lock:getJudgeQueueSize:" + queueName;

        // 尝试从缓存读取
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof Long) {
            return (Long) cached;
        } else if (cached instanceof Integer) {
            return ((Integer) cached).longValue();
        } else if (cached != null) {
            try {
                return Long.parseLong(String.valueOf(cached));
            } catch (NumberFormatException ignored) {
                // fall through to reload
            }
        }

        // 缓存未命中，获取分布式锁
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待 2 秒，锁 TTL 5 秒
            if (lock.tryLock(2, 5, TimeUnit.SECONDS)) {
                try {
                    // 双重检查缓存
                    cached = redisTemplate.opsForValue().get(cacheKey);
                    if (cached instanceof Long) {
                        return (Long) cached;
                    } else if (cached instanceof Integer) {
                        return ((Integer) cached).longValue();
                    } else if (cached != null) {
                        try {
                            return Long.parseLong(String.valueOf(cached));
                        } catch (NumberFormatException ignored) {
                            // continue to compute
                        }
                    }

                    // 计算队列长度
                    Long size = rabbitTemplate.execute(channel -> {
                        try {
                            com.rabbitmq.client.AMQP.Queue.DeclareOk ok = channel.queueDeclarePassive(queueName);
                            return (long) ok.getMessageCount();
                        } catch (java.io.IOException e) {
                            log.error("获取判题队列长度失败: queue={}", queueName, e);
                            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取判题队列长度失败: queue=" + queueName);
                        }
                    });

                    // 避免缓存 null
                    if (size == null) {
                        size = 0L;
                    }

                    // 写入缓存，设置 3 秒 TTL
                    redisTemplate.opsForValue().set(cacheKey, size, 3, TimeUnit.SECONDS);
                    return size;
                } finally {
                    lock.unlock();
                }
            } else {
                log.error("获取判题队列长度锁失败: queue={}", queueName);
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取判题队列长度锁失败: queue=" + queueName);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("获取判题队列长度锁被中断: queue={}", queueName, e);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取判题队列长度锁被中断: queue=" + queueName);
        }
    }

}
