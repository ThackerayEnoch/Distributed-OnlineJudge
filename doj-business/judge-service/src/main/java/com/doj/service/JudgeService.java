package com.doj.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.doj.common.CommonResult;
import com.doj.pojo.domain.Judge;
import com.doj.pojo.dto.SubmitIdListDTO;
import com.doj.pojo.dto.SubmitJudgeDTO;
import com.doj.pojo.dto.TestJudgeDTO;
import com.doj.pojo.vo.JudgeCaseVO;
import com.doj.pojo.vo.JudgeVO;
import com.doj.pojo.vo.SubmissionInfoVO;
import com.doj.pojo.vo.TestJudgeVO;

import java.util.HashMap;

public interface JudgeService {

    public CommonResult<Judge> submitProblemJudge(SubmitJudgeDTO judgeDto);

    public CommonResult<String> submitProblemTestJudge(TestJudgeDTO testJudgeDto);

    public CommonResult<Judge> resubmit(Long submitId);

    public CommonResult<SubmissionInfoVO> getSubmission(Long submitId);

    public CommonResult<TestJudgeVO> getTestJudgeResult(String testJudgeKey);

    public CommonResult<IPage<JudgeVO>> getJudgeList(Integer limit,
                                                     Integer currentPage,
                                                     Boolean onlyMine,
                                                     String searchPid,
                                                     Integer searchStatus,
                                                     String searchUsername,
                                                     Boolean completeProblemID,
                                                     Long gid);

    public CommonResult<Void> updateSubmission(Judge judge);

    public CommonResult<HashMap<Long, Object>> checkCommonJudgeResult(SubmitIdListDTO submitIdListDto);

    public CommonResult<HashMap<Long, Object>> checkContestJudgeResult(SubmitIdListDTO submitIdListDto);

    public CommonResult<JudgeCaseVO> getALLCaseResult(Long submitId);
}
