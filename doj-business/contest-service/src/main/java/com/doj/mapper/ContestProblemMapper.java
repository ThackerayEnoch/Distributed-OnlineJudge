package com.doj.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.doj.pojo.vo.HomeworkProblemsStatusVO;
import com.doj.pojo.vo.PersonalHomeworkProblemsVO;

@Mapper
public interface ContestProblemMapper {
    List<PersonalHomeworkProblemsVO> searchProblemsByHomeworkId(Long homeworkId, int userId);
    List<HomeworkProblemsStatusVO> searchProblemsStatusByHomeworkId(Long homeworkId);
}