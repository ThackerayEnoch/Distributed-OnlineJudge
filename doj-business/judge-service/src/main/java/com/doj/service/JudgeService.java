package com.doj.service;

import com.alibaba.fastjson2.JSONObject;
import com.doj.model.ResultData;
import com.doj.pojo.domain.Judge;
import com.doj.pojo.dto.CodeEditDTO;
import com.doj.pojo.dto.RejudgeDTO;
import com.doj.pojo.dto.SubmitJudgeDTO;
import com.doj.pojo.vo.ContestProblemVO;
import com.doj.pojo.vo.ContestVO;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

/**
 * 代码评判服务接口
 * @author ThackerayEnoch
 * @since 2025/1/12 18:41
 **/
public interface JudgeService {

    Long submitProblemJudge(SubmitJudgeDTO judgeDto, HttpServletRequest request);
    ResultData<JSONObject> getJudgeStatus(Long submitId);

    String rejudge(RejudgeDTO dto);

    List<Judge> contestRejudge(RejudgeDTO dto);
    List<Judge> contestProblemRejudge(RejudgeDTO dto);
    List<Judge> problemRejudge(RejudgeDTO dto);
    Judge submitIdRejudge(RejudgeDTO dto);

    List<ContestVO> getContestList(String content);

    List<ContestProblemVO> getContestProblemList(Long contestId);
    
    /**
     * 根据提交id获取代码
     */
    ResultData<CodeEditDTO> getCodeBySubmitId(Long submitId);
    
    /**
     * 获取用户在指定题目的最后一次提交代码
     */
    ResultData<CodeEditDTO> getLastSubmissionCode(Long pid, Long cid);
}
