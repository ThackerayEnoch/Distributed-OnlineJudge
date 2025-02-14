package com.doj.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.doj.domain.JudgeCase;
import com.doj.pojo.dto.StatusDetailJudgeDTO;
import com.doj.pojo.vo.SubmissionStatusVO;

@Mapper
public interface ContestRecordMapper {
    List<SubmissionStatusVO> searchSubmissionStatusesByHomeworkId(int offset, int limit, Long homeworkId, int userId, Boolean type);
    Integer searchSubmissionStatusesCountByHomeworkId(Long homeworkId, int userId, Boolean type);
    StatusDetailJudgeDTO getJudgeBySubmitId(Long submitId);
    List<JudgeCase> getJudgeCasesBySubmitId(Long submitId);
}