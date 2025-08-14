package com.doj.dao.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Pair;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.doj.constant.ContestConstants;
import com.doj.constant.FileConstants;
import com.doj.dao.ProblemCacheService;
import com.doj.enums.impl.ContestStatusEnum;
import com.doj.exception.APIException;
import com.doj.pojo.domain.*;
import com.doj.pojo.mapper.*;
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
    private final ProblemMapper problemMapper;
    private final ContestLanguageMapper contestLanguageMapper;
    private final GroupUserMapper groupUserMapper;
    private final ProblemCaseMapper problemCaseMapper;

    @Override
    @Cacheable(value = "submitUserAccessCheck", key = "#contestId + ':' + #problemId + ':' + #userId")
    public Pair<Boolean, APIException> userAccessCheck(Long problemId, Long contestId, Long userId) {
        Set<String> perms = AuthUtils.getLoginUserPerms();
        Pair<Boolean, APIException> pair = new Pair<>(true, null);
        if (perms != null && !perms.contains("contest:view:all")) {
            return pair;
        }
        if (!ObjectUtils.isEmpty(contestId) && contestId != 0) {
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
            if (!userExist && !groupExist) {
                return new Pair<>(false, new APIException(ContestStatusEnum.CONTEST_ACCESS_DENIED));
            }
        } else {
            // 题目被即将开始的或进行中比赛使用
            if (contestProblemMapper.isUsed(problemId)) {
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
    @Cacheable(value = "problemPermissionCache", key = "#problemId")
    public Problem problemPermissionCache(Long problemId) {
        return problemMapper.selectOne(new LambdaQueryWrapper<Problem>()
                .select(Problem::getAuth, Problem::getType, Problem::getJudgeMode)
                .eq(Problem::getId, problemId));
    }

    @Override
    @Cacheable(value = "problemExistTestCase", key = "#problemId")
    public Boolean problemExistTestCase(Long problemId) {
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
    }

    @Override
    @Cacheable(value = "contestTimeCache", key = "#contestId")
    public Contest contestTimeCache(Long contestId) {
        return contestMapper.selectOne(new LambdaQueryWrapper<>(Contest.class)
                .eq(Contest::getId, contestId)
                .select(Contest::getStartTime, Contest::getEndTime));
    }

    @Override
    @Cacheable(value = "contestAccessCheck", key = "#contestId + ':' + #userId")
    public Pair<Boolean, APIException> contestAccessCheck(Long contestId, Long userId) {
        Contest contest = contestMapper.selectOne(new LambdaQueryWrapper<>(Contest.class)
                .eq(Contest::getId, contestId)
                .select(Contest::getAuth));
        if (ObjectUtils.isEmpty(contest)) {
            return new Pair<>(false, new APIException(ContestStatusEnum.CONTEST_NOT_EXIST));
        }
        if (!Objects.equals(contest.getAuth(), ContestConstants.CONTEST_AUTH_PUBLIC)) {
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
