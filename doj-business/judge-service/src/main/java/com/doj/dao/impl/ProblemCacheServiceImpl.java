package com.doj.dao.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Pair;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.doj.annotation.RequireContestAccess;
import com.doj.annotation.RequireProblemAccess;
import com.doj.annotation.RequireProblemAdminAccess;
import com.doj.constant.ContestConstants;
import com.doj.constant.FileConstants;
import com.doj.dao.ProblemCacheService;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.enums.impl.ContestStatusEnum;
import com.doj.exception.APIException;
import com.doj.pojo.domain.*;
import com.doj.pojo.mapper.*;
import com.doj.util.AuthUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * @author ThackerayEnoch
 * @since 2025/3/2 22:41
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProblemCacheServiceImpl implements ProblemCacheService {
    private final ProblemLanguageMapper problemLanguageMapper;
    private final ProblemMapper problemMapper;
    private final ContestLanguageMapper contestLanguageMapper;
    private final RedissonClient redissonClient;
    private final ProblemCaseMapper problemCaseMapper;
    private final ContestMapper contestMapper;

    @Override
    @Cacheable(value = "getLanguages", key = "#problemId+ ':' + #contestId")
    public List<Integer> getLanguages(Long problemId, Long contestId) {
        String lockKey = "lock:getLanguages:" + problemId + ":" + contestId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待 5 秒，锁 TTL 10 秒
            if (lock.tryLock(5, 10, TimeUnit.SECONDS)) {
                try {
                    List<Integer> contestLanguages = new ArrayList<>();
                    if (ObjectUtils.isNotEmpty(contestId)) {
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
                log.error("获取getLanguages锁超时: contestId={}, problemId={}", contestId, problemId);
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取getLanguages锁超时: contestId=" + contestId + ", problemId=" + problemId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("getLanguages线程被意外中断: contestId={}, problemId={}", contestId, problemId);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "getLanguages线程被意外中断: contestId=" + contestId + ", problemId=" + problemId);
        }
    }

    @Override
    @Cacheable(value = "problemPermissionCache", key = "#problemId")
    public Problem problemPermissionCache(Long problemId) {
        String lockKey = "lock:problemPermissionCache:" + problemId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待 1 秒，锁 TTL 10 秒
            if (lock.tryLock(5, 10, TimeUnit.SECONDS)) {
                try {
                    return problemMapper.selectOne(new LambdaQueryWrapper<Problem>()
                            .select(Problem::getAuth,Problem::getDisplayId, Problem::getType, Problem::getJudgeMode,Problem::getIsRemote)
                            .eq(Problem::getId, problemId));
                } finally {
                    lock.unlock();
                }
            } else {
                log.error("获取problemPermissionCache锁超时: problemId={}", problemId);
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取problemPermissionCache锁超时: problemId=" + problemId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("problemPermissionCache线程被意外中断: problemId={}", problemId);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "problemPermissionCache线程被意外中断: problemId=" + problemId);
        }
    }

    @Override
    @Cacheable(value = "problemExistTestCase", key = "#problemId")
    public Boolean problemExistTestCase(Long problemId) {
        String lockKey = "lock:problemExistTestCase:" + problemId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待 1 秒，锁 TTL 10 秒
            if (lock.tryLock(5, 10, TimeUnit.SECONDS)) {
                try {
                    // 检查数据库中的测试用例数量
                    Long testCaseCount = problemCaseMapper.selectCount(
                            new LambdaQueryWrapper<ProblemCase>().eq(ProblemCase::getPid, problemId)
                    );

                    // 检查文件系统中的测试用例文件数量
                    String testCasePath = FileConstants.TESTCASE_FOLDER_PATH + FileConstants.PROBLEM_TESTCASE_FOLDER_PREFIX + problemId;
                    int fileCount = 0;
                    if (FileUtil.exist(testCasePath) && FileUtil.isDirectory(testCasePath)) {
                        // 获取目录下所有文件的数量（不包括子目录）
                        fileCount = FileUtil.listFileNames(testCasePath).size();
                    }

                    // 数据库有记录或文件系统中有文件都认为存在测试用例
                    return testCaseCount > 0 && fileCount > 0;
                } finally {
                    lock.unlock();
                }
            } else {
                log.error("获取problemExistTestCase锁超时: problemId={}", problemId);
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取problemExistTestCase锁超时: problemId=" + problemId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("problemExistTestCase线程被意外中断: problemId={}", problemId);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "problemExistTestCase线程被意外中断: problemId=" + problemId);
        }
    }

    @Override
    @Cacheable(value = "contestStaticSimpleInfoCache", key = "#contestId")
    public Contest contestStaticSimpleInfoCache(Long contestId) {
        String lockKey = "lock:contestStaticSimpleInfoCache:" + contestId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待 1 秒，锁 TTL 10 秒
            if (lock.tryLock(2, 5, TimeUnit.SECONDS)) {
                try {
                    // 查询比赛的基本信息
                    return contestMapper.selectOne(new LambdaQueryWrapper<Contest>().eq(Contest::getId, contestId)
                            .select(Contest::getCodeShare, Contest::getOpenCaseResult));
                } finally {
                    lock.unlock();
                }
            } else {
                log.error("获取contestStaticSimpleInfoCache锁超时: contestId={}", contestId);
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取contestStaticSimpleInfoCache锁超时: contestId=" + contestId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("contestStaticSimpleInfoCache线程被意外中断: contestId={}", contestId);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "contestStaticSimpleInfoCache线程被意外中断: contestId=" + contestId);
        }
    }

    @Override
    @RequireContestAccess(contestId = "#contestId")
    public void contestAccessCheck(Long contestId, Long userId) {
        // 使用切面进行权限校验
    }

    @Override
    @RequireProblemAccess(problemId = "#problemId")
    public void problemAccessCheck(Long problemId, Long userId) {
        // 使用切面进行权限校验
    }

}
