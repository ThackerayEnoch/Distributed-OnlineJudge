package com.doj.cache.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.doj.cache.CacheService;
import com.doj.common.entity.Problem;
import com.doj.dao.ProblemEntityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/17 15:56
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CacheServiceImpl implements CacheService {

    private final RedissonClient redissonClient;
    private final ProblemEntityService problemEntityService;

    @Override
    @Cacheable(value = "problemJudgeInfo", key = "#problemId")
    public Problem getProblemJudgeInfo(Long problemId) {
        String lockKey = "lock:problemJudgeInfo:" + problemId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待 1 秒，锁 TTL 10 秒
            if (lock.tryLock(5, 10, TimeUnit.SECONDS)) {
                try {
                    QueryWrapper<Problem> problemQueryWrapper = new QueryWrapper<>();
                    problemQueryWrapper.select("id",
                                    "type",
                                    "io_score",
                                    "difficulty",
                                    "judge_mode",
                                    "judge_case_mode",
                                    "time_limit",
                                    "memory_limit",
                                    "stack_limit",
                                    "user_extra_file",
                                    "judge_extra_file",
                                    "case_version",
                                    "spj_code",
                                    "spj_language",
                                    "display_id",
                                    "is_remove_end_blank",
                                    "is_file_io",
                                    "io_read_file_name",
                                    "io_write_file_name")
                            .eq("id", problemId);
                    return problemEntityService.getOne(problemQueryWrapper);
                } finally {
                    lock.unlock();
                }
            } else {
                log.error("获取problemJudgeInfo锁失败: problemId={}", problemId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("problemJudgeInfo线程被意外中断: problemId={}", problemId);
        }
        return null;
    }
}
