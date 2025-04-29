package com.doj.pojo.dao.impl;

import cn.hutool.core.lang.Pair;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.doj.constant.ContestConstants;
import com.doj.domain.*;
import com.doj.enums.impl.ContestStatusEnum;
import com.doj.enums.impl.ProblemEnum;
import com.doj.exception.APIException;
import com.doj.mapper.*;
import com.doj.pojo.dao.ProblemCacheService;
import com.doj.util.AuthUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * @author ThackerayEnoch
 * @since 2025/3/2 22:41
 */
@Service
@RequiredArgsConstructor
public class ProblemCacheServiceImpl implements ProblemCacheService {
    private final ContestProblemMapper contestProblemMapper;
    private final ProblemMapper problemMapper;
    private final ContestMapper contestMapper;
    private final ContestUserMapper contestUserMapper;
    private final ProblemLanguageMapper problemLanguageMapper;
    private final ContestLanguageMapper contestLanguageMapper;
    private final GroupUserMapper groupUserMapper;
    private final ContestCollaboratorMapper contestCollaboratorMapper;

    @Override
    @Cacheable(value = "userAccessCheck", key = "#contestId + ':' + #problemId + ':' + #userId")
    public Pair<Boolean, APIException> userAccessCheck(Long problemId, Long contestId, Long userId) {
        Set<String> perms = AuthUtils.getLoginUserPerms();
        Pair<Boolean, APIException> pair = new Pair<>(true, null);
        if (ObjectUtils.isNotEmpty(contestId)) {
            // 比赛非可见
            Contest contest = contestMapper.selectOne(new LambdaQueryWrapper<>(Contest.class)
                    .eq(Contest::getId, contestId)
                    .select(Contest::getVisible));
            if (ObjectUtils.isEmpty(contest) || !contest.getVisible()) {
                return new Pair<>(false, new APIException(ContestStatusEnum.CONTEST_NOT_EXIST));
            }
            // 题目存在
            boolean problemExist = contestProblemMapper.exists(new LambdaQueryWrapper<>(ContestProblem.class)
                    .eq(ContestProblem::getContestId, contestId)
                    .eq(ContestProblem::getProblemId, problemId));
            if (!problemExist) {
                return new Pair<>(false, new APIException(ContestStatusEnum.CONTEST_PROBLEM_NOT_EXIST));
            }
            // 用户有权访问
            boolean userExist = contestUserMapper.exists(new LambdaQueryWrapper<>(ContestUser.class)
                    .eq(ContestUser::getContestId, contestId)
                    .eq(ContestUser::getUserId, userId));
            boolean groupExist = groupUserMapper.exist(contestId, userId);
            if (!userExist && !groupExist && !perms.contains("contest:view:all")) {
                return new Pair<>(false, new APIException(ContestStatusEnum.CONTEST_ACCESS_DENIED));
            }
        } else {
            // 题目被即将开始的或进行中比赛使用
            if (contestProblemMapper.isUsed(problemId) && !perms.contains("contest:view:all")) {
                return new Pair<>(false, new APIException(ContestStatusEnum.CONTEST_PROBLEM_USED));
            }
        }
        return pair;
    }

    @Override
    @Cacheable(value = "getLanguages", key = "#problemId+ ':' + #contestId")
    public List<Integer> getLanguages(Long problemId, Long contestId) {
        List<Integer> contestLanguages = new ArrayList<>();
        if (ObjectUtils.isNotEmpty(contestId)) {
            contestLanguages = contestLanguageMapper.getContestLanguageIdsByContestId(contestId);
        }
        List<Integer> problemLanguages = problemLanguageMapper.getProblemLanguageIdsByProblemId(problemId);
        if (!contestLanguages.isEmpty()) {
            problemLanguages.retainAll(contestLanguages);
        }
        return problemLanguages;
    }

    @Override
    public Pair<Boolean, APIException> contestTimeCheck(Long contestId) {
        Contest contest = contestMapper.selectOne(new LambdaQueryWrapper<>(Contest.class)
                .eq(Contest::getId, contestId)
                .select(Contest::getStartTime));
        // contest非空
        if (ObjectUtils.isEmpty(contest)) {
            return new Pair<>(false, new APIException(ContestStatusEnum.CONTEST_NOT_EXIST));
        }
        long currentTime = System.currentTimeMillis();
        if (contest.getStartTime().getTime() > currentTime) {
            return new Pair<>(false, new APIException(ContestStatusEnum.CONTEST_NOT_START));
        }
        return new Pair<>(true, null);
    }

    @Override
    @Cacheable(value = "contestAccessCheck", key = "#contestId + ':' + #userId")
    public Pair<Boolean, APIException> contestAccessCheck(Long contestId, Long userId) {
        Contest contest = contestMapper.selectOne(new LambdaQueryWrapper<>(Contest.class)
                .eq(Contest::getId, contestId)
                .select(Contest::getAuth, Contest::getUid));
        if (ObjectUtils.isEmpty(contest)) {
            return new Pair<>(false, new APIException(ContestStatusEnum.CONTEST_NOT_EXIST));
        }
        if (!Objects.equals(contest.getAuth(), ContestConstants.CONTEST_AUTH_PUBLIC)) {
            Set<String> perms = AuthUtils.getLoginUserPerms();
            boolean userExist = contestUserMapper.exists(new LambdaQueryWrapper<>(ContestUser.class)
                    .eq(ContestUser::getContestId, contestId)
                    .eq(ContestUser::getUserId, userId));
            boolean groupExist = groupUserMapper.exist(contestId, userId);
            boolean isCreator = contest.getUid().equals(userId);
            boolean collaboratorExist = contestCollaboratorMapper.exists(new LambdaQueryWrapper<ContestCollaborator>()
                    .eq(ContestCollaborator::getContestId, contestId)
                    .eq(ContestCollaborator::getUserId, userId));
            if (!isCreator && !collaboratorExist && !userExist && !groupExist && !perms.contains("contest:view:all")) {
                return new Pair<>(false, new APIException(ContestStatusEnum.CONTEST_ACCESS_DENIED));
            }
        }
        return new Pair<>(true, null);
    }

    @Override
    @Cacheable(value = "contestTimeCache", key = "#contestId")
    public Contest contestTimeCache(Long contestId) {
        return contestMapper.selectOne(new LambdaQueryWrapper<>(Contest.class)
                .eq(Contest::getId, contestId)
                .select(Contest::getStartTime, Contest::getEndTime));
    }

    @Override
    public void adminProblemAccessCheck(Long id) {
        Long uid = AuthUtils.getLoginUserId();
        Problem problem = problemMapper.selectOne(new LambdaQueryWrapper<Problem>()
                .eq(Problem::getId, id)
                .select(Problem::getCreatedUser, Problem::getId));
        if (!AuthUtils.getLoginUserPerms().contains("problem:view:all") && !problem.getCreatedUser().equals(uid)) {
            throw new APIException(ProblemEnum.PROBLEM_ACCESS_DENIED, "您无权更新该题目");
        }
    }

    @Override
    @Cacheable(value = "isContestCreatorOrCollaborator", key = "#contestId + ':' + #uid")
    public boolean isCreatorOrCollaborator(Long contestId, Long uid) {
        Contest contest = contestMapper.selectOne(new LambdaQueryWrapper<Contest>()
                .eq(Contest::getId, contestId)
                .select(Contest::getUid, Contest::getId));
        if (ObjectUtils.isEmpty(contest)) {
            return false;
        }
        boolean isCreator = contest.getUid().equals(uid);
        boolean isCollaborator = contestCollaboratorMapper.exists(new LambdaQueryWrapper<ContestCollaborator>()
                .eq(ContestCollaborator::getContestId, contestId)
                .eq(ContestCollaborator::getUserId, uid));
        return isCollaborator || isCreator;
    }
}
