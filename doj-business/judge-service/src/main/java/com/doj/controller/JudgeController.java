package com.doj.controller;

import com.alibaba.fastjson2.JSONObject;
import com.doj.model.ResultData;
import com.doj.pojo.domain.Judge;
import com.doj.pojo.dto.SubmitJudgeDTO;
import com.doj.service.JudgeService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 处理代码评判相关业务
 *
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
    @PostMapping(value = "/judge/submit")
    public ResultData<Judge> submitProblemJudge(@RequestBody SubmitJudgeDTO judgeDto, HttpServletRequest request) {
        return judgeService.submitProblemJudge(judgeDto, request);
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