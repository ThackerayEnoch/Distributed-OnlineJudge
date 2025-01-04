package com.doj.controller;

import com.alibaba.fastjson2.JSONObject;
import com.doj.service.ProblemService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Problem模块Controller
 *
 * @author ThackerayEnoch
 * @since 2025/1/2 13:57
 */
@RestController
@RequestMapping()
@RequiredArgsConstructor
public class ProblemController {
    private final ProblemService problemService;

    @GetMapping("/problems")
    List<JSONObject> getAllProblems(@RequestParam int currentPage) {
        return problemService.getAllProblems(currentPage, 30);
    }

    @GetMapping("/problems/count")
    JSONObject getProblemsCount() {
        return problemService.getProblemsCount();
    }

    @GetMapping("/problem")
    JSONObject getProblemById(@RequestParam Long problemId) {
        return problemService.getProblemById(problemId);
    }
}
