package com.doj.controller;

import com.alibaba.fastjson2.JSONObject;
import com.doj.service.ProblemService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Problem模块Controller
 *
 * @author ThackerayEnoch
 * @since 2025/1/2 13:57
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class ProblemController {
    private final ProblemService problemService;
    /**
     * 获取所有题目
     * @author ThackerayEnoch
     * @since 2025/1/12 18:41
     **/
    @PreAuthorize("hasAuthority('problem:view')")
    @GetMapping("/problems")
    List<JSONObject> getAllProblems(@RequestParam int currentPage) {
        return problemService.getAllProblems(currentPage, 30);
    }
    /**
     * 获取所有题目数量
     * @author ThackerayEnoch
     * @since 2025/1/12 18:42
     **/
    @PreAuthorize("hasAuthority('problem:view')")
    @GetMapping("/problems/count")
    JSONObject getProblemsCount() {
        return problemService.getProblemsCount();
    }
    /**
     * 根据题目ID获取题目信息
     * @author ThackerayEnoch
     * @since 2025/1/12 18:42
     **/
    @PreAuthorize("hasAuthority('problem:view')")
    @GetMapping("/problem/{problemId}")
    JSONObject getProblemById(@PathVariable("problemId") Long problemId) {
        return problemService.getProblemById(problemId);
    }
}