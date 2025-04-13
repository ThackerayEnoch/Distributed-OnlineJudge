package com.doj.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doj.Service.FileService;
import com.doj.constant.AuthConstants;
import com.doj.constant.ContestConstants;
import com.doj.constant.FileConstants;
import com.doj.constant.JudgeConstants;
import com.doj.domain.*;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.enums.impl.ContestStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.ContestMapper;
import com.doj.mapper.ContestProblemMapper;
import com.doj.mapper.ContestUserMapper;
import com.doj.model.ImageData;
import com.doj.pojo.dao.ContestCacheMapperService;
import com.doj.pojo.dto.JoinHomeworkDTO;
import com.doj.pojo.vo.BlockContestInfoVO;
import com.doj.pojo.vo.HomeworkProblemsVO;
import com.doj.pojo.vo.HomeworkSummaryVO;
import com.doj.pojo.vo.HomeworksVO;
import com.doj.pojo.vo.Rank.ProblemData;
import com.doj.pojo.vo.Rank.RankProblem;
import com.doj.pojo.vo.Rank.RankVO;
import com.doj.pojo.vo.Rank.UserProblemData;
import com.doj.service.HomeworkService;
import com.doj.util.AuthUtils;
import com.doj.util.FileUtils;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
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
    private final FileService fileService;
    private final ContestUserMapper contestUserMapper;
    private ContestMapper contestMapper;
    private ContestProblemMapper contestProblemMapper;
    private final ContestCacheMapperService contestCacheMapperService;

    @Override
    public List<HomeworksVO> getHomeworks(int currentPage, String type, String content) {
        Long uid = AuthUtils.getLoginUserId();
        if (!"all".equals(type) && !"own".equals(type)) {
            throw new APIException(ContestStatusEnum.TYPE_NOT_SUPPORT);
        }
        boolean isAdmin = AuthUtils.getLoginUserPerms().contains("contest:view:all");
        return contestMapper.getHomeworks(currentPage, 20, type, uid, content,isAdmin);
    }

    @Override
    public Integer getHomeworksCount(String type, String content) {
        Long uid = AuthUtils.getLoginUserId();
        if (!"all".equals(type) && !"own".equals(type)) {
            throw new APIException(ContestStatusEnum.TYPE_NOT_SUPPORT);
        }
        boolean isAdmin = AuthUtils.getLoginUserPerms().contains("contest:view:all");
        return contestMapper.getHomeworksCount(type, uid, content,isAdmin);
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

    @Override
    public String joinHomework(JoinHomeworkDTO dto) {
        Long uid = AuthUtils.getLoginUserId();
        Contest contest = contestMapper.selectOne(new LambdaQueryWrapper<Contest>()
                .eq(Contest::getId, dto.getContestId())
                .select(Contest::getAuth, Contest::getPassword,Contest::getEndTime));
        if (ObjectUtils.isEmpty(contest)) {
            throw new APIException(ContestStatusEnum.CONTEST_NOT_EXIST);
        }
        // 时间校验
        if(contest.getEndTime().before(new Date())){
            throw new APIException(ContestStatusEnum.CONTEST_HAS_ENDED);
        }
        if (Objects.equals(contest.getAuth(), ContestConstants.CONTEST_AUTH_PROTECTED)) {
            if (ObjectUtils.isEmpty(dto.getPassword())) {
                throw new APIException(CommonStatusEnum.BAD_REQUEST, "密码不可为空");
            }
            if (!contest.getPassword().equals(dto.getPassword())) {
                throw new APIException(ContestStatusEnum.PASSWORD_ERROR);
            }
        } else if (Objects.equals(contest.getAuth(), ContestConstants.CONTEST_AUTH_PRIVATE)) {
            throw new APIException(ContestStatusEnum.PRIVATE_CONTEST);
        }
        try {
            ContestUser contestUser = ContestUser.builder()
                    .contestId(dto.getContestId())
                    .userId(uid)
                    .createTime(new Date())
                    .updateTime(new Date())
                    .build();
            contestUserMapper.insert(contestUser);
        } catch (DuplicateKeyException e) {
            throw new APIException(ContestStatusEnum.USER_ALREADY_EXIST);
        }
        // 清除Redis指定缓存
        contestCacheMapperService.clearContestUserCache(dto.getContestId(), uid);

        return "加入成功";
    }

    @Override
    public BlockContestInfoVO getBlockContestInfo(Long id) {
        Contest contest = contestMapper.selectOne(new LambdaQueryWrapper<Contest>()
                .eq(Contest::getId, id)
                .select(Contest::getAuth, Contest::getTitle));
        if (ObjectUtils.isEmpty(contest)) {
            throw new APIException(ContestStatusEnum.CONTEST_NOT_EXIST);
        }
        return BlockContestInfoVO.builder()
                .title(contest.getTitle())
                .auth(contest.getAuth())
                .build();
    }

    @Override
    public ResponseEntity<Resource> loadImages(String filename) {
        ImageData imageData = fileService.getCachedImageData(FileConstants.CONTEST_FILE_BASE_PATH, filename);
        ByteArrayResource resource = new ByteArrayResource(imageData.getContent());
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(FileUtils.getImageContentType(filename)))
                .body(resource);
    }


    HomeworkSummaryVO accessCheck(Long contestId) {
        Long uid = AuthUtils.getLoginUserId();
        Set<String> perms = AuthUtils.getLoginUserPerms();
        HomeworkSummaryVO homeworkSummaryVO = contestCacheMapperService.contestStaticInfoCache(contestId);
        if (ObjectUtils.isEmpty(homeworkSummaryVO)) {
            throw new APIException(ContestStatusEnum.CONTEST_NOT_EXIST);
        }
        // 非特权用户校验访问权限
        if (!perms.contains("contest:view:all") && !contestCacheMapperService.isContestCreatorOrCollaborator(contestId, uid)) {
            if (!homeworkSummaryVO.getVisible()) {
                throw new APIException(ContestStatusEnum.CONTEST_NOT_EXIST);
            }
            if (!contestCacheMapperService.contestUserAccessCheck(contestId, uid)) {
                throw new APIException(ContestStatusEnum.CONTEST_ACCESS_DENIED, "你没有权限访问该作业");
            }
            Date now = new Date();
            if (now.before(homeworkSummaryVO.getStartTime())) {
                throw new APIException(ContestStatusEnum.CONTEST_NOT_START);
            }
        }
        return homeworkSummaryVO;
    }
}
