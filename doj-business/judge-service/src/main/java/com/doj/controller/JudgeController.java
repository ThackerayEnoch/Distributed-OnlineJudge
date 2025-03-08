package com.doj.controller;

import com.alibaba.fastjson2.JSONObject;
import com.doj.model.ResultData;
import com.doj.pojo.domain.Judge;
import com.doj.pojo.dto.RejudgeDTO;
import com.doj.pojo.dto.SubmitJudgeDTO;
import com.doj.service.JudgeService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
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
    @PostMapping( "/judge/submit")
    public ResultData<Judge> submitProblemJudge(@Valid @RequestBody SubmitJudgeDTO judgeDto, HttpServletRequest request) {
        return judgeService.submitProblemJudge(judgeDto, request);
    }
    /**
     * 重判
     * @author ThackerayEnoch
     * @since 2025/3/5 22:14
     **/
    @PostMapping( "/judge/rejudge")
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

}