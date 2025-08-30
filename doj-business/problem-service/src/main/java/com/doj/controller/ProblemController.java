package com.doj.controller;

import com.alibaba.fastjson2.JSONObject;
import com.doj.annotation.RequireContestAccess;
import com.doj.annotation.RequireProblemAccess;
import org.springframework.core.io.Resource;
import com.doj.pojo.vo.ProblemAndStatisticsVO;
import com.doj.pojo.vo.ProblemStatVO;
import com.doj.pojo.vo.ProblemVO;
import com.doj.service.ProblemService;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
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
     *
     * @author ThackerayEnoch
     * @since 2025/1/12 18:41
     **/
    @GetMapping("/problems")
    List<ProblemAndStatisticsVO> getAllProblems(@RequestParam int currentPage, @RequestParam String content
            ,@RequestParam(required = false,name="tagIds") List<Long> tagIds) {
        return problemService.getAllProblems(currentPage, content, 30,tagIds);
    }

    /**
     * 获取所有题目数量
     *
     * @author ThackerayEnoch
     * @since 2025/1/12 18:42
     **/
    @GetMapping("/problems/count")
    JSONObject getProblemsCount(@RequestParam String content,@RequestParam(required = false,name="tagIds") List<Long>  tagIds) {
        return problemService.getProblemsCount(content,tagIds);
    }

    /**
     * 根据题目ID获取题目信息
     *
     * @author ThackerayEnoch
     * @since 2025/1/12 18:42
     **/
    @GetMapping("/problem/{problemId}")
    @RequireContestAccess(contestId = "#contestId")
    @RequireProblemAccess(problemId = "#problemId",contestId = "#contestId")
    ProblemVO getProblemById(@NotNull @PathVariable("problemId") Long problemId, @RequestParam(value = "contestId", required = false) Long contestId) {
        return problemService.getProblemById(problemId,contestId);
    }

    /**
     * 获取Problem详情统计信息
     * @param problemId 题目ID
     * @param contestId 比赛ID
     * @author ThackerayEnoch
     * @since 2025/3/2 22:25
     **/
    @GetMapping("/problem/{problemId}/statistics")
    @RequireContestAccess(contestId = "#contestId")
    @RequireProblemAccess(problemId = "#problemId",contestId = "#contestId")
    ProblemStatVO getProblemStatistics(@NotNull @PathVariable("problemId") Long problemId, @RequestParam(value = "contestId", required = false) Long contestId) {
        return problemService.getProblemStatistics(problemId,contestId);
    }
    /**
     * 获取题目图片
     * @param fileName 文件名
     * @author ThackerayEnoch
     * @since 2025/3/27 18:17
     **/
    @GetMapping("/problem/upload/{filename}")
    ResponseEntity<Resource> loadFile(@PathVariable("filename") String fileName) {
        return problemService.loadFile(fileName);
    }
    /**
     * 前端调用，防止题目界面发呆时间过长Token失效。
     * @author ThackerayEnoch
     * @since 2025/3/29 21:44
     **/
    @GetMapping("/survive")
    public String survive() {
        return "survive";
    }
}