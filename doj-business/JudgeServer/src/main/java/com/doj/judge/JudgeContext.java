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
import org.springframework.stereotype.Component;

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
    private final ContestUserSolvedMapper contestUserSolvedMapper;
    private final ContestSolvedProblemMapper contestSolvedProblemMapper;
    private final ProblemStatisticsMapper problemStatisticsMapper;

    @Resource
    private LanguageConfigLoader languageConfigLoader;
    @Autowired
    private ContestMapper contestMapper;
    @Autowired
    private JudgeMapper judgeMapper;

    public Judge Judge(Problem problem, Judge judge) {

        // c和c++为一倍时间和空间，其它语言为2倍时间和空间
        LanguageConfig languageConfig = languageConfigLoader.getLanguageConfigByName(judge.getLanguage());
        if (languageConfig.getSrcName() == null
            || (!languageConfig.getSrcName().endsWith(".c")
                && !languageConfig.getSrcName().endsWith(".cpp"))) {
            problem.setTimeLimit(problem.getTimeLimit() * 2);
            problem.setMemoryLimit(problem.getMemoryLimit() * 2);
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

    public void judgeReStatistics(Long submitId) {
        Judge judge = judgeMapper.selectById(submitId);
        if (judge.getCid() != 0) {
            List<Judge> judges = judgeMapper.selectList(new LambdaQueryWrapper<Judge>()
                    .eq(Judge::getCid, judge.getCid())
                    .eq(Judge::getPId, judge.getPId())
                    .eq(Judge::getUId, judge.getUId())
                    .orderByAsc(Judge::getSubmitId));
            ContestUserSolved userSolved = ContestUserSolved.builder()
                    .tries(0)
                    .penalty(0)
                    .score(0)
                    .build();
            ContestSolvedProblem contestSolved = contestSolvedProblemMapper.selectOne(new LambdaQueryWrapper<ContestSolvedProblem>()
                    .eq(ContestSolvedProblem::getContestId, judge.getCid())
                    .eq(ContestSolvedProblem::getProblemId, judge.getPId()));
            for (Judge j : judges) {
                contestSolved.setTotal(contestSolved.getTotal() + 1);
                userSolved.setTries(userSolved.getTries() + 1);
                if (Objects.equals(j.getStatus(), Constants.Judge.STATUS_ACCEPTED.getStatus())) {
                    userSolved.setIsSolved(true);
                    userSolved.setSolvedSubmitId(j.getSubmitId());
                    userSolved.setSolvedTime((int) ((j.getCreateTime().getTime() - judge.getCreateTime().getTime()) / 1000));
                    userSolved.setScore(j.getScore());
                    contestSolved.setSolved(contestSolved.getSolved() + 1);
                    break;
                } else {
                    userSolved.setScore(Math.max(userSolved.getScore(), j.getScore()));
                    userSolved.setPenalty(userSolved.getPenalty() + 1200);
                }
            }
            // 比赛提交
            contestSolvedProblemMapper.updateById(contestSolved);
            contestUserSolvedMapper.update(new LambdaUpdateWrapper<ContestUserSolved>()
                    .eq(ContestUserSolved::getContestId, judge.getCid())
                    .eq(ContestUserSolved::getProblemId, judge.getPId())
                    .eq(ContestUserSolved::getUserId, judge.getUId())
                    .set(ContestUserSolved::getTries, userSolved.getTries())
                    .set(ContestUserSolved::getPenalty, userSolved.getPenalty())
                    .set(ContestUserSolved::getScore, userSolved.getScore())
                    .set(ContestUserSolved::getIsSolved, userSolved.getIsSolved())
                    .set(ContestUserSolved::getSolvedSubmitId, userSolved.getSolvedSubmitId())
                    .set(ContestUserSolved::getSolvedTime, userSolved.getSolvedTime())
            );
        } else {
            // 非比赛提交
            List<Judge> judges = judgeMapper.selectList(new LambdaQueryWrapper<Judge>()
                    .eq(Judge::getPId, judge.getPId())
                    .eq(Judge::getUId, judge.getUId())
                    .orderByAsc(Judge::getSubmitId));
            UserSolvedProblem userSolved = userSolvedProblemEntityService.getBaseMapper().selectOne(new LambdaQueryWrapper<UserSolvedProblem>()
                    .eq(UserSolvedProblem::getProblemId, judge.getPId())
                    .eq(UserSolvedProblem::getUserId, judge.getUId()));
            userSolved.setScore(0);
            userSolved.setIsSolved(false);
            userSolved.setSolvedTime(null);
            userSolved.setSubmitId(null);
            ProblemStatistics statistics = problemStatisticsMapper.selectOne(new LambdaQueryWrapper<ProblemStatistics>()
                    .eq(ProblemStatistics::getProblemId, judge.getPId()));
            for (Judge j : judges) {
                switch (j.getStatus()) {
                    case JudgeStatusConstants.STATUS_ACCEPTED:
                        statistics.setAcCount(statistics.getAcCount() + 1);
                        break;
                    case JudgeStatusConstants.STATUS_WRONG_ANSWER:
                        statistics.setWaCount(statistics.getWaCount() + 1);
                        break;
                    case JudgeStatusConstants.STATUS_TIME_LIMIT_EXCEEDED:
                        statistics.setTleCount(statistics.getTleCount() + 1);
                        break;
                    case JudgeStatusConstants.STATUS_MEMORY_LIMIT_EXCEEDED:
                        statistics.setMleCount(statistics.getMleCount() + 1);
                        break;
                    case JudgeStatusConstants.STATUS_RUNTIME_ERROR:
                        statistics.setReCount(statistics.getReCount() + 1);
                        break;
                    case JudgeStatusConstants.STATUS_COMPILE_ERROR:
                        statistics.setCeCount(statistics.getCeCount() + 1);
                        break;
                    default:
                        break;
                }
                statistics.setSubmissionCount(statistics.getSubmissionCount() + 1);
                if (Objects.equals(j.getStatus(), Constants.Judge.STATUS_ACCEPTED.getStatus())) {
                    userSolved.setIsSolved(true);
                    userSolved.setSubmitId(j.getSubmitId());
                    userSolved.setSolvedTime(j.getCreateTime());
                    userSolved.setScore(j.getScore());
                    break;
                } else {
                    userSolved.setScore(Math.max(userSolved.getScore(), j.getScore()));
                }
            }
            userSolvedProblemEntityService.updateById(userSolved);
            problemStatisticsMapper.updateById(statistics);
        }
    }

    public void updateOtherTable(Long submitId,
                                 Integer status,
                                 Long cid,
                                 Long uid,
                                 Long pid,
                                 Long gid,
                                 Integer score,
                                 Date submitTime) {
        if (cid == 0) {
            // 非比赛提交
            // 如果是AC,就更新user_solved_problem表,
            UserSolvedProblem userSolved = userSolvedProblemEntityService.getBaseMapper().selectOne(new LambdaQueryWrapper<UserSolvedProblem>()
                    .eq(UserSolvedProblem::getProblemId, pid)
                    .eq(UserSolvedProblem::getUserId, uid));
            // 仅处理未AC过的提交
            if (ObjectUtils.isNotEmpty(userSolved) && userSolved.getIsSolved()) {
                return;
            }
            if (status.intValue() == Constants.Judge.STATUS_ACCEPTED.getStatus()) {
                userSolvedProblemEntityService.saveOrUpdate(UserSolvedProblem.builder()
                        .problemId(pid)
                        .userId(uid)
                        .submitId(submitId)
                        .solvedTime(new Date())
                        .isSolved(true)
                        .score(score)
                        .build()
                );
            }
            ProblemStatistics statistics = problemStatisticsMapper.selectOne(new LambdaQueryWrapper<ProblemStatistics>()
                    .eq(ProblemStatistics::getProblemId, pid));
            if (ObjectUtils.isEmpty(statistics)) {
                statistics = ProblemStatistics.builder()
                        .id(null)
                        .problemId(pid)
                        .submissionCount(0)
                        .acCount(0)
                        .waCount(0)
                        .tleCount(0)
                        .mleCount(0)
                        .ceCount(0)
                        .reCount(0)
                        .otherCount(0)
                        .oiAverageScore(0.00)
                        .oiSubmissionCount(0)
                        .version(0)
                        .build();
            }
            statistics.setSubmissionCount(statistics.getSubmissionCount() + 1);
            statistics.setUpdateTime(new Date());
            switch (status) {
                case JudgeStatusConstants.STATUS_ACCEPTED:
                    statistics.setAcCount(statistics.getAcCount() + 1);
                    break;
                case JudgeStatusConstants.STATUS_WRONG_ANSWER:
                    statistics.setWaCount(statistics.getWaCount() + 1);
                    break;
                case JudgeStatusConstants.STATUS_TIME_LIMIT_EXCEEDED:
                    statistics.setTleCount(statistics.getTleCount() + 1);
                    break;
                case JudgeStatusConstants.STATUS_MEMORY_LIMIT_EXCEEDED:
                    statistics.setMleCount(statistics.getMleCount() + 1);
                    break;
                case JudgeStatusConstants.STATUS_RUNTIME_ERROR:
                    statistics.setReCount(statistics.getReCount() + 1);
                    break;
                case JudgeStatusConstants.STATUS_COMPILE_ERROR:
                    statistics.setCeCount(statistics.getCeCount() + 1);
                    break;
                default:
                    break;
            }
            problemStatisticsMapper.insertOrUpdate(statistics);
        } else {
            // 比赛提交
            ContestUserSolved userSolved = contestUserSolvedMapper.selectOne(new LambdaQueryWrapper<ContestUserSolved>()
                    .eq(ContestUserSolved::getContestId, cid)
                    .eq(ContestUserSolved::getProblemId, pid)
                    .eq(ContestUserSolved::getUserId, uid));
            // 已AC 放弃统计
            if (ObjectUtils.isNotEmpty(userSolved) && userSolved.getIsSolved()) {
                return;
            }
            Contest contest = contestMapper.selectOne(new LambdaQueryWrapper<Contest>()
                    .select(Contest::getStartTime)
                    .eq(Contest::getId, cid));
            Judge judge = judgeMapper.selectOne(new LambdaQueryWrapper<Judge>()
                    .select(Judge::getCreateTime)
                    .eq(Judge::getSubmitId, submitId));
            ContestSolvedProblem contestSolved = contestSolvedProblemMapper.selectOne(new LambdaQueryWrapper<ContestSolvedProblem>()
                    .eq(ContestSolvedProblem::getContestId, cid)
                    .eq(ContestSolvedProblem::getProblemId, pid));

            if (ObjectUtils.isEmpty(userSolved)) {
                userSolved = ContestUserSolved.builder()
                        .id(null)
                        .contestId(cid)
                        .problemId(pid)
                        .userId(uid)
                        .isSolved(false)
                        .solvedSubmitId(null)
                        .solvedTime(null)
                        .tries(0)
                        .penalty(0)
                        .score(0)
                        .build();
            }
            if (ObjectUtils.isEmpty(contestSolved)) {
                contestSolved = ContestSolvedProblem.builder()
                        .id(null)
                        .contestId(cid)
                        .problemId(pid)
                        .solved(0)
                        .total(0)
                        .createTime(new Date())
                        .updateTime(new Date())
                        .build();
            }
            // 处理比赛用户提交统计
            if (!userSolved.getIsSolved() && (
                    status == JudgeStatusConstants.STATUS_ACCEPTED ||
                    status == JudgeStatusConstants.STATUS_WRONG_ANSWER ||
                    status == JudgeStatusConstants.STATUS_TIME_LIMIT_EXCEEDED ||
                    status == JudgeStatusConstants.STATUS_MEMORY_LIMIT_EXCEEDED ||
                    status == JudgeStatusConstants.STATUS_PARTIAL_ACCEPTED ||
                    status == JudgeStatusConstants.STATUS_PRESENTATION_ERROR
            )) {
                // 未AC处理，已AC过不作统计
                userSolved.setTries(userSolved.getTries() + 1);
                contestSolved.setTotal(contestSolved.getTotal() + 1);
                if (status == JudgeStatusConstants.STATUS_ACCEPTED) {
                    userSolved.setIsSolved(true);
                    userSolved.setSolvedTime((int) ((judge.getCreateTime().getTime() - contest.getStartTime().getTime()) / 1000));
                    userSolved.setScore(score);
                    userSolved.setSolvedSubmitId(submitId);
                    contestSolved.setSolved(contestSolved.getSolved() + 1);
                } else {
                    userSolved.setScore(Math.max(userSolved.getScore(), score));
                    userSolved.setPenalty(userSolved.getPenalty() + 1200);
                }
                contestUserSolvedMapper.insertOrUpdate(userSolved);
            }
            contestSolvedProblemMapper.insertOrUpdate(contestSolved);
        }
    }
}