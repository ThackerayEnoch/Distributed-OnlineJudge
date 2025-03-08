package com.doj.service.impl;

import cn.hutool.core.lang.Pair;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doj.constant.ProblemConstants;
import com.doj.domain.Problem;
import com.doj.domain.ProblemStatistics;
import com.doj.enums.impl.ProblemEnum;
import com.doj.exception.APIException;
import com.doj.mapper.*;
import com.doj.pojo.bo.ProblemStatBO;
import com.doj.pojo.dao.ProblemCacheService;
import com.doj.pojo.vo.ProblemAndStatisticsVO;
import com.doj.pojo.vo.ProblemStatVO;
import com.doj.pojo.vo.ProblemVO;
import com.doj.service.ProblemService;
import com.doj.util.AuthUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * Problem模块Service实现类
 *
 * @author ThackerayEnoch
 * @since 2025/1/2 14:01
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ProblemServiceImpl implements ProblemService {
    private final ProblemMapper problemMapper;
    private final ProblemCacheService problemCacheService;
    private final ProblemStatisticsMapper problemStatisticsMapper;

    /**
     * 获取所有题目
     *
     * @return 所有题目
     */
    @Override
    public List<JSONObject> getAllProblems(int currentPage, String content, int pageSize) {
        List<ProblemAndStatisticsVO> result = problemMapper.getProblemsPage(currentPage, content, pageSize);
        List<JSONObject> problems = new ArrayList<>();
        for (ProblemAndStatisticsVO problem : result) {
            JSONObject problemJson = new JSONObject();
            problemJson.put("id", problem.getId());
            problemJson.put("displayId", problem.getDisplayId());
            problemJson.put("title", problem.getTitle());
            problemJson.put("difficulty", problem.getDifficulty());
            problemJson.put("submissionCount", problem.getSubmissionCount());
            problemJson.put("acCount", problem.getAcCount());
            problemJson.put("waCount", problem.getWaCount());
            problemJson.put("tleCount", problem.getTleCount());
            problemJson.put("mleCount", problem.getMleCount());
            problemJson.put("reCount", problem.getReCount());
            problemJson.put("ceCount", problem.getCeCount());
            problemJson.put("oiSubmissionCount", problem.getOiSubmissionCount());
            problemJson.put("oiAverageScore", problem.getOiAverageScore());
            problemJson.put("hasDo", problem.isHasDo());
            problems.add(problemJson);
        }
        return problems;
    }

    /**
     * 获取所有题目数量
     *
     * @author ThackerayEnoch
     * @since 2025/1/12 18:45
     **/
    @Override
    public JSONObject getProblemsCount(String content) {
        JSONObject json = new JSONObject();
        json.put("count", problemMapper.getProblemsCount(content));
        json.put("totalProblems", problemMapper.getTotalProblems());
        return json;
    }

    /**
     * 根据题目ID获取题目信息
     *
     * @author ThackerayEnoch
     * @since 2025/1/12 18:46
     **/
    @Override
    public ProblemVO getProblemById(Long problemId, Long contestId) {
        Long uid = AuthUtils.getLoginUserId();
        if (ObjectUtils.isNotEmpty(contestId)) {
            Pair<Boolean, APIException> pair = problemCacheService.contestTimeCheck(contestId);
            if (!pair.getKey()) {
                throw pair.getValue();
            }
            Pair<Boolean, APIException> pair2 = problemCacheService.userAccessCheck(problemId, contestId, uid);
            if (!pair2.getKey()) {
                throw pair2.getValue();
            }
        }
        ProblemVO result = problemMapper.getProblemById(problemId);
        if (!(result.getAuth() == ProblemConstants.PROBLEM_AUTH_PUBLIC)) {
            throw new APIException(ProblemEnum.PROBLEM_ACCESS_DENIED);
        }
        List<Integer> problemLanguages = problemCacheService.getLanguages(problemId, contestId);
        result.setAllowLanguages(problemLanguages);
        return result;
    }

    /**
     * 获取Problem详情统计信息
     *
     * @author ThackerayEnoch
     * @since 2025/3/2 22:53
     **/
    @Override
    public ProblemStatVO getProblemStatistics(Long problemId, Long contestId) {
        Long uid = AuthUtils.getLoginUserId();
        if (ObjectUtils.isNotEmpty(contestId)) {
            Pair<Boolean, APIException> pair = problemCacheService.userAccessCheck(problemId, contestId, uid);
            if (!pair.getKey()) {
                throw pair.getValue();
            }
        }
        Integer auth = problemMapper.selectOne(new LambdaQueryWrapper<Problem>()
                        .eq(Problem::getId, problemId)
                        .select(Problem::getAuth))
                .getAuth();
        if (!(auth == ProblemConstants.PROBLEM_AUTH_PUBLIC)) {
            throw new APIException(ProblemEnum.PROBLEM_ACCESS_DENIED);
        }
        ProblemStatVO problemStatVO = ProblemStatVO.builder()
                .totalSubmission(0)
                .solvedCount(0)
                .userScore(0)
                .isSolved(null)
                .build();
        ProblemStatBO statistics;
        if (ObjectUtils.isNotEmpty(contestId)) {
            statistics = problemStatisticsMapper.getContestProblemStat(problemId, contestId, uid);
        } else {
            statistics = problemStatisticsMapper.getProblemStat(problemId, uid);
        }
        if (ObjectUtils.isNotEmpty(statistics)) {
            problemStatVO.setTotalSubmission(statistics.getTotalSubmission());
            problemStatVO.setSolvedCount(statistics.getSolvedCount());
            problemStatVO.setIsSolved(statistics.getIsSolved());
            problemStatVO.setUserScore(statistics.getScore());
        }

        return problemStatVO;
    }
}
