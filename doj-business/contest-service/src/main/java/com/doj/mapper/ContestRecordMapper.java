package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.ContestRecord;
import com.doj.pojo.bo.AdminContestProblemStatusBO;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;
import java.util.Map;
import com.doj.domain.JudgeCase;
import com.doj.pojo.dto.StatusDetailJudgeDTO;
import com.doj.pojo.vo.SubmissionStatusVO;
import java.util.List;

@Mapper
public interface ContestRecordMapper extends BaseMapper<ContestRecord> {
    List<AdminContestProblemStatusBO> getContestProblemStatus(Long contestId);
       List<SubmissionStatusVO> searchSubmissionStatusesByHomeworkId(int offset, int limit, Long homeworkId, int userId, Boolean type);
    Integer searchSubmissionStatusesCountByHomeworkId(Long homeworkId, int userId, Boolean type);
    StatusDetailJudgeDTO getJudgeBySubmitId(Long submitId);
    List<JudgeCase> getJudgeCasesBySubmitId(Long submitId);
    Integer getHomeworkProblemsCount(Long homeworkId);
    List<Map<String,Object>> getRankByHomeworkId(Long homeworkId,List<Integer> problemIds);
}