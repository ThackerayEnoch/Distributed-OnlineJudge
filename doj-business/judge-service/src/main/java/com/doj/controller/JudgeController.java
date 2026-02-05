package com.doj.controller;

import com.alibaba.fastjson2.JSONObject;
import com.doj.annotation.RequireContestAccess;
import com.doj.annotation.RequireProblemAccess;
import com.doj.model.ResultData;
import com.doj.pojo.dto.CodeEditDTO;
import com.doj.pojo.dto.RejudgeDTO;
import com.doj.pojo.dto.SubmitJudgeDTO;
import com.doj.pojo.vo.ContestProblemVO;
import com.doj.pojo.vo.ContestVO;
import com.doj.service.JudgeService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 处理代码评判相关业务
 *
 * @author ThackerayEnoch
 * @since 2025/1/3 20:30
 */
@RestController
@RequestMapping
public class JudgeController {


    @Autowired
    private JudgeService judgeService;

    /**
     * 提交代码评判
     *
     * @author ThackerayEnoch
     * @since 2025/1/12 18:34
     **/
    @PostMapping("/judge/submit")
    @RequireContestAccess(contestId = "#judgeDto.cid")
    @RequireProblemAccess(problemId = "#judgeDto.pid", contestId = "#judgeDto.cid")
    public Long submitProblemJudge(@Valid @RequestBody SubmitJudgeDTO judgeDto, HttpServletRequest request) {
        return judgeService.submitProblemJudge(judgeDto, request);
    }

    /**
     * 重判
     *
     * @author ThackerayEnoch
     * @since 2025/3/5 22:14
     **/
    @PostMapping("/judge/rejudge")
    @PreAuthorize("@Perm.hasPermissionPrefix('judge:rejudge')")
    public String rejudge(@Valid @RequestBody RejudgeDTO dto) {
        return judgeService.rejudge(dto);
    }

    /**
     * 获取单个测评的评判状态
     *
     * @author ThackerayEnoch
     * @since 2025/1/12 18:34
     **/
    @GetMapping("/judge/status/{submitId}")
    public ResultData<JSONObject> getJudgeStatus(@PathVariable Long submitId) {
        return judgeService.getJudgeStatus(submitId);
    }

    /**
     * 重判页面搜索比赛
     *
     * @param content 标题
     * @author ThackerayEnoch
     * @since 2025/3/24 15:13
     **/
    @GetMapping("/rejudge/contest")
    @PreAuthorize("@Perm.hasPermissionPrefix('judge:rejudge')")
    public List<ContestVO> getContestList(@NotBlank @RequestParam("content") String content) {
        return judgeService.getContestList(content);
    }

    /**
     * 重判界面获取比赛题目
     *
     * @author ThackerayEnoch
     * @since 2025/3/24 15:18
     **/
    @GetMapping("/rejudge/contest/problem")
    @PreAuthorize("@Perm.hasPermissionPrefix('judge:rejudge')")
    public List<ContestProblemVO> getContestProblemList(@NotNull @RequestParam("contestId") Long contestId) {
        return judgeService.getContestProblemList(contestId);
    }

    /**
     * 根据提交id获取代码
     *
     * @param submitId 提交id
     * @return 代码编辑DTO
     * @author ThackerayEnoch
     * @since 2026/2/5
     **/
    @GetMapping("/judge/code/{submitId}")
    public ResultData<CodeEditDTO> getCodeBySubmitId(@PathVariable Long submitId) {
        return judgeService.getCodeBySubmitId(submitId);
    }

    /**
     * 获取用户在指定题目的最后一次提交代码
     *
     * @param pid 题目id
     * @param cid 比赛id（可选，0表示非比赛题目）
     * @return 代码编辑DTO
     * @author ThackerayEnoch
     * @since 2026/2/5
     **/
    @GetMapping("/judge/code/last")
    @RequireProblemAccess(problemId = "#pid", contestId = "#cid")
    public ResultData<CodeEditDTO> getLastSubmissionCode(
            @NotNull @RequestParam("pid") Long pid,
            @RequestParam(value = "cid", defaultValue = "0") Long cid) {
        return judgeService.getLastSubmissionCode(pid, cid);
    }

}