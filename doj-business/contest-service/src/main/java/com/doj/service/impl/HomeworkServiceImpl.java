package com.doj.service.impl;

import com.doj.domain.ContestProblem;
import com.doj.domain.ContestRecord;
import com.doj.domain.UserInfo;
import com.doj.enums.impl.ContestStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.ContestMapper;
import com.doj.mapper.ContestProblemMapper;
import com.doj.pojo.dao.ContestCacheMapperService;
import com.doj.pojo.vo.HomeworkProblemsVO;
import com.doj.pojo.vo.HomeworkSummaryVO;
import com.doj.pojo.vo.HomeworksVO;
import com.doj.pojo.vo.Rank.ProblemData;
import com.doj.pojo.vo.Rank.RankProblem;
import com.doj.pojo.vo.Rank.RankVO;
import com.doj.pojo.vo.Rank.UserProblemData;
import com.doj.service.HomeworkService;
import com.doj.util.AuthUtils;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 作业服务实现类
 *
 * @author ThackerayEnoch
 * @since 2025/1/24 20:03
 */
@Slf4j
@Service
@Transactional
@AllArgsConstructor
public class HomeworkServiceImpl implements HomeworkService {

    private ContestMapper contestMapper;
    private ContestProblemMapper contestProblemMapper;
    private final ContestCacheMapperService contestCacheMapperService;

    @Override
    public List<HomeworksVO> getHomeworks(int currentPage, String type, String content) {
        Long uid = AuthUtils.getLoginUserId();
        Set<String> perms = AuthUtils.getLoginUserPerms();
        if (!"all".equals(type) && !"own".equals(type)) {
            throw new APIException(ContestStatusEnum.TYPE_NOT_SUPPORT);
        }
        if ("all".equals(type) && !perms.contains("contest:view:all")) {
            return List.of();
        }
        return contestMapper.getHomeworks(currentPage, 20, type, uid, content);
    }

    @Override
    public Integer getHomeworksCount(String type, String content) {
        Long uid = AuthUtils.getLoginUserId();
        Set<String> perms = AuthUtils.getLoginUserPerms();
        if (!"all".equals(type) && !"own".equals(type)) {
            throw new APIException(ContestStatusEnum.TYPE_NOT_SUPPORT);
        }
        if ("all".equals(type) && !perms.contains("contest:view:all")) {
            return 0;
        }
        return contestMapper.getHomeworksCount(type, uid, content);
    }


    @Override
    public HomeworkSummaryVO searchHomeworksById(Long homeworkId) {
        return accessCheck(homeworkId);
    }

    @Override
    public List<HomeworkProblemsVO> searchProblemsByHomeworkId(Long homeworkId) {
        accessCheck(homeworkId);
        return contestProblemMapper.searchProblemsByHomeworkId(homeworkId, AuthUtils.getLoginUserId());
    }

    @Override
    public RankVO searchRankByHomeworkId(Long homeworkId) {
        accessCheck(homeworkId);
        // 获取比赛题目信息(有缓存)
        List<ContestProblem> contestProblems = contestCacheMapperService.contestProblemCache(homeworkId);
        List<RankProblem> rankProblems = contestProblems.stream()
                .map(contestProblem -> RankProblem.builder()
                        .problemId(contestProblem.getProblemId())
                        .displayId(contestProblem.getDisplayId())
                        .build())
                .toList();
        // 形成Map<Long,Integer>的题目ID和题目序号的映射
        // 获取用户信息(有缓存)
        List<UserInfo> userInfos = contestCacheMapperService.contestUserInfoCache(homeworkId);
        // 获取用户做题记录(实时+缓存)
        ArrayList<ContestRecord> contestRecords = new ArrayList<>(contestCacheMapperService.contestRecordCache(homeworkId));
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

    HomeworkSummaryVO accessCheck(Long contestId) {
        Long uid = AuthUtils.getLoginUserId();
        Set<String> perms = AuthUtils.getLoginUserPerms();
        HomeworkSummaryVO homeworkSummaryVO = contestCacheMapperService.contestStaticInfoCache(contestId);
        if (ObjectUtils.isEmpty(homeworkSummaryVO)) {
            throw new APIException(ContestStatusEnum.CONTEST_NOT_EXIST);
        }
        Date now = new Date();
        if (now.before(homeworkSummaryVO.getStartTime())) {
            throw new APIException(ContestStatusEnum.CONTEST_NOT_START);
        }
        if (!contestCacheMapperService.contestUserAccessCheck(contestId, uid) && !perms.contains("contest:view:all")) {
            throw new APIException(ContestStatusEnum.CONTEST_ACCESS_DENIED, "你没有权限访问该作业");
        }
        return homeworkSummaryVO;
    }
}
