package com.doj.service;

import com.alibaba.fastjson2.JSONObject;
import com.doj.model.ResultData;
import com.doj.pojo.domain.Judge;
import com.doj.pojo.dto.SubmitJudgeDTO;
import jakarta.servlet.http.HttpServletRequest;


public interface JudgeService {

    ResultData<Judge> submitProblemJudge(SubmitJudgeDTO judgeDto, HttpServletRequest request);
    ResultData<JSONObject> getJudgeStatus(Long submitId);

}
