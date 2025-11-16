package com.doj.judge;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.doj.common.JudgeStatusConstants;
import com.doj.common.entity.*;
import com.doj.common.exception.SystemError;
import com.doj.dao.ContestRecordEntityService;
import com.doj.dao.UserSolvedProblemEntityService;
import com.doj.dto.TestJudgeReq;
import com.doj.dto.TestJudgeRes;
import com.doj.judge.entity.LanguageConfig;
import com.doj.mapper.*;
import com.doj.util.Constants;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

/**
 * @Author: Himit_ZH
 * @Date: 2022/3/12 15:49
 * @Description:
 */
@Component
@RequiredArgsConstructor
public class JudgeContext {

    private final JudgeStrategy judgeStrategy;
    private final UserSolvedProblemEntityService userSolvedProblemEntityService;
    private final ContestRecordEntityService contestRecordEntityService;
    private final ContestSolvedProblemMapper contestSolvedProblemMapper;
    private final ProblemStatisticsMapper problemStatisticsMapper;

    @Resource
    private LanguageConfigLoader languageConfigLoader;
    @Autowired
    private UserSolvedProblemMapper userSolvedProblemMapper;

    public Judge Judge(Problem problem, Judge judge) {

        // c和c++为一倍时间和空间，其它语言为2倍时间和空间
        LanguageConfig languageConfig = languageConfigLoader.getLanguageConfigByName(judge.getLanguage());
        if (languageConfig.getSrcName() == null
                || (!languageConfig.getSrcName().endsWith(".c")
                && !languageConfig.getSrcName().endsWith(".cpp"))) {
            problem.setTimeLimit(problem.getTimeLimit() * 2);
            problem.setMemoryLimit(problem.getMemoryLimit() + 512);
        }

        HashMap<String, Object> judgeResult = judgeStrategy.judge(problem, judge);

        Judge finalJudgeRes = new Judge();
        finalJudgeRes.setSubmitId(judge.getSubmitId());
        // 如果是编译失败、提交错误或者系统错误就有错误提醒
        if (judgeResult.get("code") == Constants.Judge.STATUS_COMPILE_ERROR.getStatus() ||
                judgeResult.get("code") == Constants.Judge.STATUS_SYSTEM_ERROR.getStatus() ||
                judgeResult.get("code") == Constants.Judge.STATUS_RUNTIME_ERROR.getStatus() ||
                judgeResult.get("code") == Constants.Judge.STATUS_SUBMITTED_FAILED.getStatus()) {
            finalJudgeRes.setErrorMessage((String) judgeResult.getOrDefault("errMsg", ""));
        }
        // 设置最终结果状态码
        finalJudgeRes.setStatus((Integer) judgeResult.get("code"));
        // 设置最大时间和最大空间不超过题目限制时间和空间
        // kb
        Integer memory = (Integer) judgeResult.get("memory");
        finalJudgeRes.setMemory(Math.min(memory, problem.getMemoryLimit() * 1024));
        // ms
        Integer time = (Integer) judgeResult.get("time");
        finalJudgeRes.setTime(Math.min(time, problem.getTimeLimit()));
        // score
        finalJudgeRes.setScore((Integer) judgeResult.getOrDefault("score", null));
        // oi_rank_score
        finalJudgeRes.setOiRankScore((Integer) judgeResult.getOrDefault("oiRankScore", null));

        return finalJudgeRes;
    }

    public TestJudgeRes testJudge(TestJudgeReq testJudgeReq) {
        // c和c++为一倍时间和空间，其它语言为2倍时间和空间
        LanguageConfig languageConfig = languageConfigLoader.getLanguageConfigByName(testJudgeReq.getLanguage());
        if (languageConfig.getSrcName() == null
                || (!languageConfig.getSrcName().endsWith(".c")
                && !languageConfig.getSrcName().endsWith(".cpp"))) {
            testJudgeReq.setTimeLimit(testJudgeReq.getTimeLimit() * 2);
            testJudgeReq.setMemoryLimit(testJudgeReq.getMemoryLimit() * 2);
        }
        return judgeStrategy.testJudge(testJudgeReq);
    }

    public Boolean compileSpj(String code, Long pid, String spjLanguage, HashMap<String, String> extraFiles) throws SystemError, SystemError {
        return Compiler.compileSpj(code, pid, spjLanguage, extraFiles);
    }

    public Boolean compileInteractive(String code, Long pid, String interactiveLanguage, HashMap<String, String> extraFiles) throws SystemError {
        return Compiler.compileInteractive(code, pid, interactiveLanguage, extraFiles);
    }

    @Retryable(retryFor = Exception.class,
            maxAttempts = 5,
            backoff = @Backoff(delay = 500, multiplier = 1.4))
    @Transactional
    public void updateUserSolvedProblemTable(Long submitId, Integer status, Long uid, Long pid, Integer score, Boolean isRejudge) {
        // 1. 处理 UserSolvedProblem 表
        UserSolvedProblem userSolved = userSolvedProblemEntityService.getBaseMapper().selectOne(
                new LambdaQueryWrapper<UserSolvedProblem>()
                        .eq(UserSolvedProblem::getProblemId, pid)
                        .eq(UserSolvedProblem::getUserId, uid));

        // 仅处理未AC过的提交
        if (!isRejudge && ObjectUtils.isNotEmpty(userSolved) && userSolved.getIsSolved()) {
            return;
        }

        Date now = new Date();
        if (isRejudge) {
            // 重判时，仅更新与当前 submitId 相关的记录
            userSolvedProblemEntityService.getBaseMapper().update(null,
                    new LambdaUpdateWrapper<UserSolvedProblem>()
                            .eq(UserSolvedProblem::getSubmitId, submitId)
                            .set(UserSolvedProblem::getIsSolved, false)
                            .set(UserSolvedProblem::getUpdateTime, now));
        }

        // 使用 INSERT ... ON DUPLICATE KEY UPDATE 处理 UserSolvedProblem
        if (ObjectUtils.isEmpty(userSolved)) {
            userSolvedProblemMapper.insertOrUpdateUserSolved(uid, pid, submitId,
                    Objects.equals(status, Constants.Judge.STATUS_ACCEPTED.getStatus()), now);
        } else if (Objects.equals(status, Constants.Judge.STATUS_ACCEPTED.getStatus())) {
            userSolvedProblemMapper.insertOrUpdateUserSolved(uid, pid, submitId, true, now);
        }

        // 2. 处理 ProblemStatistics 表
        problemStatisticsMapper.incrementStatistics(pid, status, now);
    }

    @Retryable(retryFor = Exception.class,
            maxAttempts = 5,
            backoff = @Backoff(delay = 500, multiplier = 1.4))
    @Transactional
    public void updateContestSolvedProblem(Long uid, Long contestId, Long problemId, Integer status) {
        if (contestRecordEntityService.getBaseMapper().exists(new LambdaQueryWrapper<ContestRecord>()
                .eq(ContestRecord::getContestId, contestId)
                .eq(ContestRecord::getProblemId, problemId)
                .eq(ContestRecord::getUserId, uid)
                .eq(ContestRecord::getStatus, 1))) {
            return;
        }
        int solved = status == JudgeStatusConstants.STATUS_ACCEPTED ? 1 : 0;
        // 使用 INSERT ... ON DUPLICATE KEY UPDATE
        contestSolvedProblemMapper.insertOrUpdate(contestId, problemId, solved, 1, new Date(), new Date());
    }

    public void updateOtherTable(Long submitId,
                                 Integer status,
                                 Long cid,
                                 Long uid,
                                 Long pid,
                                 Integer score,
                                 Integer useTime,
                                 Boolean isRejudge) {
        updateUserSolvedProblemTable(submitId, status, uid, pid, score, isRejudge);
        if (cid != 0) {
            updateContestSolvedProblem(uid, cid, pid, status);
            contestRecordEntityService.updateContestRecord(score, status, submitId, useTime);
        }
    }
}