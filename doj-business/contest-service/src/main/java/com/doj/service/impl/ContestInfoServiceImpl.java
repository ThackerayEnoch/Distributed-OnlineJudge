package com.doj.service.impl;

import com.doj.Service.FileService;
import com.doj.constant.FileConstants;
import com.doj.domain.ContestProblem;
import com.doj.domain.ContestRecord;
import com.doj.domain.UserInfo;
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
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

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

    @Override
    public ContestSummaryVO getContestDetail(Long contestId) {
        return contestCacheMapperService.contestStaticInfoCache(contestId);
    }

    @Override
    public List<ContestProblemsVO> getContestProblems(Long contestId) {
        return contestProblemMapper.getContestProblems(contestId, AuthUtils.getLoginUserId());
    }

    @Override
    public RankVO getContestRank(Long contestId) {
        // 获取比赛题目信息(有缓存)
        List<ContestProblem> contestProblems = contestCacheMapperService.contestProblemCache(contestId);
        List<RankProblem> rankProblems = contestProblems.stream()
                .map(contestProblem -> RankProblem.builder()
                        .problemId(contestProblem.getProblemId())
                        .displayId(contestProblem.getDisplayId())
                        .build())
                .toList();
        // 形成Map<Long,Integer>的题目ID和题目序号的映射
        // 获取用户信息(有缓存)
        List<UserInfo> userInfos = contestCacheMapperService.contestUserInfoCache(contestId);
        // 获取用户做题记录(实时+缓存)
        ArrayList<ContestRecord> contestRecords = new ArrayList<>(contestCacheMapperService.contestRecordCache(contestId));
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
                if (problemData.getIsSolved()) {
                    continue;
                }
                if (record.getStatus() == 1) {
                    problemData.setIsSolved(true);
                    problemData.setTries(problemData.getTries() + 1);
                    problemData.setSolvedTime(record.getTime());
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
                    totalPenalty += problemData.getSolvedTime() + (problemData.getTries() - 1) * 1200;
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
        return RankVO.builder()
                .problems(rankProblems)
                .users(userProblemData)
                .build();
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
