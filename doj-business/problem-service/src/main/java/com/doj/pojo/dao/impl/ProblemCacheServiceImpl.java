package com.doj.pojo.dao.impl;

import cn.hutool.core.lang.Pair;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.doj.constant.ContestConstants;
import com.doj.domain.Contest;
import com.doj.domain.ContestProblem;
import com.doj.domain.ContestUser;
import com.doj.enums.impl.ContestStatusEnum;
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
    private final ContestMapper contestMapper;
    private final ContestUserMapper contestUserMapper;
    private final ProblemLanguageMapper problemLanguageMapper;
    private final ContestLanguageMapper contestLanguageMapper;

    @Override
    @Cacheable(value = "userAccessCheck", key = "#contestId + ':' + #problemId + ':' + #userId")
    public Pair<Boolean, APIException> userAccessCheck(Long problemId, Long contestId, Long userId) {
        Pair<Boolean, APIException> pair = new Pair<>(true, null);
        if (!ObjectUtils.isEmpty(contestId)) {
            Contest contest = contestMapper.selectOne(new LambdaQueryWrapper<>(Contest.class)
                .eq(Contest::getId, contestId)
                .select(Contest::getAuth));
            // 题目存在
            boolean problemExist = contestProblemMapper.exists(new LambdaQueryWrapper<>(ContestProblem.class)
                    .eq(ContestProblem::getContestId, contestId)
                    .eq(ContestProblem::getProblemId, problemId));
            if (!problemExist) {
                return new Pair<>(false, new APIException(ContestStatusEnum.CONTEST_PROBLEM_NOT_EXIST));
            }
            // 用户有权访问
            if (!Objects.equals(contest.getAuth(), ContestConstants.CONTEST_AUTH_PUBLIC)) {
                Set<String> perms = AuthUtils.getLoginUserPerms();
                boolean userExist = contestUserMapper.exists(new LambdaQueryWrapper<>(ContestUser.class)
                        .eq(ContestUser::getContestId, contestId)
                        .eq(ContestUser::getUserId, userId));
                if (!userExist && !perms.contains("contest:view:all")) {
                    return new Pair<>(false, new APIException(ContestStatusEnum.CONTEST_ACCESS_DENIED));
                }
            }
        }
        return pair;
    }

    @Override
    @Cacheable(value = "getLanguages", key = "#problemId+ ':' + #contestId")
    public List<Integer> getLanguages(Long problemId, Long contestId) {
        List<Integer> contestLanguages = new ArrayList<>();
        if(ObjectUtils.isNotEmpty(contestId)) {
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
                .select(Contest::getAuth));
        if(ObjectUtils.isEmpty(contest)) {
            return new Pair<>(false, new APIException(ContestStatusEnum.CONTEST_NOT_EXIST));
        }
        if(!Objects.equals(contest.getAuth(), ContestConstants.CONTEST_AUTH_PUBLIC)) {
            Set<String> perms = AuthUtils.getLoginUserPerms();
            boolean userExist = contestUserMapper.exists(new LambdaQueryWrapper<>(ContestUser.class)
                    .eq(ContestUser::getContestId, contestId)
                    .eq(ContestUser::getUserId, userId));
            if (!userExist && !perms.contains("contest:view:all")) {
                return new Pair<>(false, new APIException(ContestStatusEnum.CONTEST_ACCESS_DENIED));
            }
        }
        return new Pair<>(true, null);
    }
}
