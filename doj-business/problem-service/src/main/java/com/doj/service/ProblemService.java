package com.doj.service;

import com.alibaba.fastjson2.JSONObject;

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
    List<JSONObject> getAllProblems(int currentPage, int pageSize);

    JSONObject getProblemsCount();

    JSONObject getProblemById(Long problemId);
}
