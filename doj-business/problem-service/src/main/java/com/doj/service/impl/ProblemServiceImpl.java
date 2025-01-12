package com.doj.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.doj.mapper.ProblemMapper;
import com.doj.pojo.vo.ProblemAndStatisticsVO;
import com.doj.pojo.vo.ProblemVO;
import com.doj.service.ProblemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Problem模块Service实现类
 *
 * @author ThackerayEnoch
 * @since 2025/1/2 14:01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProblemServiceImpl implements ProblemService {
    private final ProblemMapper problemMapper;

    /**
     * 获取所有题目
     *
     * @return 所有题目
     */
    @Override
    @Cacheable(value = "getAllProblems", key = "#currentPage")
    public List<JSONObject> getAllProblems(int currentPage, int pageSize) {
        List<ProblemAndStatisticsVO> result = problemMapper.getProblemsPage(currentPage, pageSize);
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
     * @author ThackerayEnoch
     * @since 2025/1/12 18:45
     **/
    @Override
    @Cacheable(value = "getProblemsCount")
    public JSONObject getProblemsCount() {
        JSONObject json = new JSONObject();
        json.put("count", problemMapper.getProblemsCount());
        return json;
    }
    /**
     * 根据题目ID获取题目信息
     * @author ThackerayEnoch
     * @since 2025/1/12 18:46
     **/
    @Override
    @Cacheable(value = "getProblemById", key = "#problemId")
    public JSONObject getProblemById(Long problemId) {
        ProblemVO result = problemMapper.getProblemById(problemId);
        JSONObject json = new JSONObject();
        json.put("id", result.getId());
        json.put("displayId", result.getDisplayId());
        json.put("judgeMode", result.getJudgeMode());
        json.put("title", result.getTitle());
        json.put("type", result.getType());
        json.put("timeLimit", result.getTimeLimit());
        json.put("memoryLimit", result.getMemoryLimit());
        json.put("stackLimit", result.getStackLimit());
        json.put("description", result.getDescription());
        json.put("input", result.getInput());
        json.put("output", result.getOutput());
        json.put("inputExamples", result.getInputExamples());
        json.put("outputExamples", result.getOutputExamples());
        json.put("source", result.getSource());
        json.put("difficulty", result.getDifficulty());
        json.put("hint", result.getHint());
        json.put("auth", result.getAuth());
        json.put("ioScore", result.getIoScore());
        json.put("codeShare", result.getCodeShare());
        json.put("userExtraFile", result.getUserExtraFile());
        json.put("isRemoveEndBlank", result.getIsRemoveEndBlank());
        json.put("openCaseResult", result.getOpenCaseResult());
        json.put("caseVersion", result.getCaseVersion());
        json.put("isUploadCase", result.getIsUploadCase());
        json.put("modifiedUser", result.getModifiedUser());
        json.put("nickname",result.getNickname());
        json.put("createTime", result.getCreateTime());
        json.put("updateTime", result.getUpdateTime());
        return json;
    }
}
