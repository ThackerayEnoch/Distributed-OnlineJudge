package com.doj.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.doj.pojo.vo.SubmissionStatusVO;

@Mapper
public interface ContestRecordMapper {
    List<SubmissionStatusVO> searchSubmissionStatusesByHomeworkId(int offset, int limit, Long homeworkId, int userId, Boolean type);
}