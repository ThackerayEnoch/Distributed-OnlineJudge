package com.doj.service;

import com.alibaba.fastjson2.JSONObject;
import org.springframework.core.io.Resource;
import com.doj.pojo.vo.ProblemAndStatisticsVO;
import com.doj.pojo.vo.ProblemStatVO;
import com.doj.pojo.vo.ProblemVO;
import org.springframework.http.ResponseEntity;

import java.util.List;

/**
 * 题目服务接口
 * @author ThackerayEnoch
 * @since 2025/1/2 14:00
 **/
public interface ProblemService {
    /**
     * 获取所有题目
     */
    List<ProblemAndStatisticsVO> getAllProblems(int currentPage, String content, int pageSize,List<Long>  tagIds);
    /**
     * 获取所有题目数量
     *
     * @author ThackerayEnoch
     * @since 2025/1/12 18:46
     **/
    JSONObject getProblemsCount(String content,List<Long>  tagIds);
    /**
     * 根据题目ID获取题目信息
     * @author ThackerayEnoch
     * @since 2025/1/12 18:46
     **/
    ProblemVO getProblemById(Long problemId, Long contestId);

    ProblemStatVO getProblemStatistics(Long problemId,Long contestId);

    ResponseEntity<Resource> loadFile(String fileName);
}
