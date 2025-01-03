package com.doj.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.doj.dto.ProblemAndStatisticsDTO;
import com.doj.mapper.ProblemMapper;
import com.doj.service.ProblemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
    public List<JSONObject> getAllProblems(int currentPage, int pageSize) {
        List<ProblemAndStatisticsDTO> result = problemMapper.getProblemsPage(currentPage, pageSize);
        List<JSONObject> problems = new ArrayList<>();
        for (ProblemAndStatisticsDTO problem : result) {
            JSONObject problemJson = new JSONObject();
            problemJson.put("problemId", problem.getProblemId());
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

    @Override
    public JSONObject getProblemsCount() {
        JSONObject json = new JSONObject();
        json.put("count", problemMapper.getProblemsCount());
        return json;
    }

}
