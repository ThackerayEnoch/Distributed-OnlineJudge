package com.doj.service.impl;

import com.doj.service.FileService;
import com.doj.constant.FileConstants;
import com.doj.domain.ContestProblem;
import com.doj.domain.ContestRecord;
import com.doj.domain.UserInfo;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.ContestProblemMapper;
import com.doj.model.ImageData;
import com.doj.pojo.dao.ContestCacheMapperService;
import com.doj.pojo.vo.ContestProblemsVO;
import com.doj.pojo.vo.ContestSummaryVO;
import com.doj.pojo.vo.Rank.ProblemData;
import com.doj.pojo.vo.Rank.RankProblem;
import com.doj.pojo.vo.Rank.RankVO;
import com.doj.pojo.vo.Rank.UserProblemData;
import com.doj.service.ContestInfoService;
import com.doj.util.AuthUtils;
import com.doj.util.FileUtils;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 比赛详情API实现
 *
 * @author ThackerayEnoch
 * @since 2025/7/28 09:38
 */
@Slf4j
@Service
@Transactional
@AllArgsConstructor
public class ContestInfoServiceImpl implements ContestInfoService {

    private final ContestCacheMapperService contestCacheMapperService;
    private final ContestProblemMapper contestProblemMapper;
    private final FileService fileService;
    private final RedissonClient redissonClient;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public ContestSummaryVO getContestDetail(Long contestId) {
        ContestSummaryVO contestSummaryVO = contestCacheMapperService.contestStaticInfoCache(contestId);
        contestSummaryVO.setServerTime(System.currentTimeMillis());
        return contestSummaryVO;
    }

    @Override
    public List<ContestProblemsVO> getContestProblems(Long contestId) {
        List<ContestProblemsVO> contestProblemsVOS = contestCacheMapperService.getContestProblemsStatic(contestId);
        List<ContestProblemsVO> problemStat = contestCacheMapperService.getContestProblemStat(contestId);
        List<ContestProblemsVO> userSolved = contestProblemMapper.getUserSolvedProblems(AuthUtils.getLoginUserId(), contestId);

        // 将 problemStat 转换为 Map，以 problemId 为 key
        Map<Long, ContestProblemsVO> statMap = problemStat.stream()
                .collect(Collectors.toMap(ContestProblemsVO::getProblemId, stat -> stat));

        // 将 userSolved 转换为 Map，以 problemId 为 key，保留完整的解决状态
        // 注意：使用HashMap允许null值，而不是Collectors.toMap
        Map<Long, Boolean> userSolvedMap = new HashMap<>();
        for (ContestProblemsVO vo : userSolved) {
            userSolvedMap.put(vo.getProblemId(), vo.getIsSolved());
        }

        // 拼装数据
        return contestProblemsVOS.stream()
                .map(problem -> {
                    ContestProblemsVO result = new ContestProblemsVO();
                    // 1. 设置基本信息 (displayId, title, problemId)
                    result.setDisplayId(problem.getDisplayId());
                    result.setTitle(problem.getTitle());
                    result.setProblemId(problem.getProblemId());

                    // 2. 设置统计信息 (totalSubmit, totalSolved)
                    ContestProblemsVO stat = statMap.get(problem.getProblemId());
                    if (stat != null) {
                        result.setTotalSubmit(stat.getTotalSubmit());
                        result.setTotalSolved(stat.getTotalSolved());
                    } else {
                        result.setTotalSubmit(0);
                        result.setTotalSolved(0);
                    }

                    // 3. 设置用户解决状态 (isSolved)
                    // 直接从userSolvedMap获取，保持原始状态：true(AC)、false(WA)��null(未提交)
                    result.setIsSolved(userSolvedMap.get(problem.getProblemId()));

                    return result;
                })
                .collect(Collectors.toList());
    }

    @Override
    public RankVO getContestRank(Long contestId) {
        String cacheKey = "contestRank:" + contestId;
        String lockKey = "lock:contestRank" + contestId;
        // 尝试从 Redis 获取缓存
        RankVO cachedStat = (RankVO) redisTemplate.opsForValue().get(cacheKey);
        if (cachedStat != null) {
            cachedStat.setServerTime(System.currentTimeMillis());
            return cachedStat;
        }
        // 缓存未命中，获取分布式锁
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待 5 秒，锁 TTL 10 秒
            if (lock.tryLock(5, 10, TimeUnit.SECONDS)) {
                try {
                    // 尝试从 Redis 获取缓存
                    cachedStat = (RankVO) redisTemplate.opsForValue().get(cacheKey);
                    if (cachedStat != null) {
                        cachedStat.setServerTime(System.currentTimeMillis());
                        return cachedStat;
                    }
                    // 获取比赛题目信息(有缓存)
                    List<ContestProblem> contestProblems = contestCacheMapperService.contestProblemCache(contestId);
                    List<RankProblem> rankProblems = contestProblems.stream()
                            .map(contestProblem -> RankProblem.builder()
                                    .problemId(contestProblem.getProblemId())
                                    .displayId(contestProblem.getDisplayId())
                                    .build())
                            .toList();
                    // 现有题目，因部分作业多次重复利用，删除过题目，要保证ContestRecord中是已有的题目。
                    Set<Long> existContestProblemIds = contestProblems.stream()
                            .map(ContestProblem::getProblemId)
                            .collect(Collectors.toSet());
                    // 形成Map<Long,Integer>的题目ID和题目序号的映射
                    // 获取用户信息(有缓���)
                    List<UserInfo> userInfos = contestCacheMapperService.contestUserInfoCache(contestId);
                    // 获取用户做题记录(实时+缓存)
                    ArrayList<ContestRecord> contestRecords = new ArrayList<>(contestCacheMapperService.contestRecordCache(contestId));
                    // 过滤掉题目已删除的提交记录
                    contestRecords.removeIf(record -> !existContestProblemIds.contains(record.getProblemId()));
                    // 计算每道题的首杀
                    Map<Long, ContestRecord> firstBloodMap = new HashMap<>();
                    for (ContestRecord record : contestRecords) {
                        if (record.getStatus() == 1) {
                            Long problemId = record.getProblemId();
                            ContestRecord existing = firstBloodMap.get(problemId);
                            if (existing == null || record.getTime() < existing.getTime()) {
                                firstBloodMap.put(problemId, record);
                            }
                        }
                    }
                    // 组装用户做题信息
                    List<UserProblemData> userProblemData = new ArrayList<>();
                    for (UserInfo userInfo : userInfos) {
                        List<ContestRecord> userSolved = contestRecords.stream()
                                .filter(contestRecord -> contestRecord.getUserId().equals(userInfo.getId()))
                                .toList();
                        contestRecords.removeIf(userSolved::contains);
                        Map<Long, ProblemData> problemMap = new HashMap<>();
                        for (ContestProblem contestProblem : contestProblems) {
                            problemMap.put(contestProblem.getProblemId(), ProblemData.builder()
                                    .problemId(contestProblem.getProblemId())
                                    .displayId(contestProblem.getDisplayId())
                                    .isSolved(false)
                                    .tries(0)
                                    .isFirst(false)
                                    .solvedTime(0)
                                    .build());
                        }
                        int solvedCount = 0;
                        for (ContestRecord record : userSolved) {
                            if (record.getStatus() == 0 || record.getStatus() == 5) {
                                continue;
                            }
                            ProblemData problemData = problemMap.get(record.getProblemId());
                            if (ObjectUtils.isEmpty(problemData) || problemData.getIsSolved()) {
                                continue;
                            }
                            if (record.getStatus() == 1) {
                                problemData.setIsSolved(true);
                                problemData.setTries(problemData.getTries() + 1);
                                problemData.setSolvedSubmitId(record.getSubmitId());
                                problemData.setSolvedTime(record.getTime() / 60); // 转为分钟
                                solvedCount++;

                                // 检查是否为首杀
                                ContestRecord firstBlood = firstBloodMap.get(record.getProblemId());
                                if (firstBlood != null && firstBlood.getUserId().equals(userInfo.getId())
                                        && Objects.equals(firstBlood.getTime(), record.getTime())) {
                                    problemData.setIsFirst(true);
                                }
                            } else {
                                problemData.setTries(problemData.getTries() + 1);
                            }
                            problemMap.put(record.getProblemId(), problemData);
                        }
                        List<ProblemData> problemDatas = problemMap.values().stream().toList();
                        // 总罚时计算
                        int totalPenalty = 0;
                        for (ProblemData problemData : problemDatas) {
                            if (problemData.getIsSolved()) {
                                totalPenalty += problemData.getSolvedTime() + (problemData.getTries() - 1) * 20;
                            }
                        }
                        userProblemData.add(UserProblemData.builder()
                                .userId(userInfo.getId())
                                .username(userInfo.getUsername())
                                .nickname(userInfo.getNickname())
                                .solvedCount(solvedCount)
                                .totalPenalty(totalPenalty)
                                .problems(problemDatas)
                                .build());
                    }
                    RankVO cached = RankVO.builder()
                            .problems(rankProblems)
                            .users(userProblemData)
                            .build();
                    // 将结果存入 Redis 缓存，设置过期时间为 5 秒
                    cached.setCacheStartTime(System.currentTimeMillis());
                    cached.setServerTime(System.currentTimeMillis());
                    redisTemplate.opsForValue().set(cacheKey, cached, 5, TimeUnit.SECONDS);
                    return cached;
                } finally {
                    lock.unlock();
                }
            } else {
                log.error("获取ProblemRank锁失败: contestId={}", contestId);
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取ProblemRank锁失败: contestId=" + contestId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("ProblemRank线程被意外中断: contestId={}", contestId);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "ProblemRank线程被意外中断: contestId=" + contestId);
        }
    }

    @Override
    public ResponseEntity<Resource> loadContestImages(String filename) {
        ImageData imageData = fileService.getCachedImageData(FileConstants.CONTEST_FILE_BASE_PATH, filename);
        ByteArrayResource resource = new ByteArrayResource(imageData.getContent());
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(FileUtils.getImageContentType(filename)))
                .body(resource);
    }
}
