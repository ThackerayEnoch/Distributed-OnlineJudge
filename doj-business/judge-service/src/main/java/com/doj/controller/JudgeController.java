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
 * @Author: Himit_ZH
 * @Date: 2020/10/27 20:52
 * @Description: 处理代码评判相关业务
 */
@RestController
@RequestMapping("/judge")
public class JudgeController {


    @Autowired
    private JudgeService judgeService;


    @PostMapping(value = "/submit")
    public ResultData<Judge> submitProblemJudge(@RequestBody SubmitJudgeDTO judgeDto, HttpServletRequest request) {
        return judgeService.submitProblemJudge(judgeDto,request);
    }
    @GetMapping("/status/{submitId}")
    public ResultData<JSONObject> getJudgeStatus(@PathVariable Long submitId) {
        return judgeService.getJudgeStatus(submitId);
    }

}