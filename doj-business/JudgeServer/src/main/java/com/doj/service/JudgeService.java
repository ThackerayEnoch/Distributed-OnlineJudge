package com.doj.service;


import com.doj.common.entity.Judge;
import com.doj.common.exception.SystemError;
import com.doj.dto.TestJudgeReq;
import com.doj.dto.TestJudgeRes;
import com.doj.dto.ToJudgeDTO;

import java.util.HashMap;

public interface JudgeService {

    public void judge(Judge judge);

    public TestJudgeRes testJudge(TestJudgeReq testJudgeReq);

    public void remoteJudge(ToJudgeDTO toJudgeDTO);

    public Boolean compileSpj(String code, Long pid, String spjLanguage, HashMap<String, String> extraFiles) throws SystemError;

    public Boolean compileInteractive(String code, Long pid, String interactiveLanguage, HashMap<String, String> extraFiles) throws SystemError;

}
