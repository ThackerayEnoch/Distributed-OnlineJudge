package com.doj.service;

import com.doj.pojo.vo.PersonalHomeworkProblemsVO;
import com.doj.pojo.vo.StatusDetailVO;
import com.doj.pojo.vo.SubmissionStatusVO;
import com.doj.pojo.vo.HomeworkProblemsStatusVO;
import com.doj.pojo.vo.HomeworkSummaryVO;
import com.doj.pojo.vo.HomeworksVO;

import java.util.List;
import java.util.Map;

/**
 * 作业服务接口
 * @author ThackerayEnoch
 * @since 2025/1/24 20:04
 **/
public interface HomeworkService {
    List<HomeworksVO> getHomeworks(int currentPage);
    Integer getHomeworksCount();
    List<HomeworksVO> searchHomeworks(int currentPage, String type, String homeworkName);
    Integer searchHomeworksCount(String type, String homeworkName);
    HomeworkSummaryVO searchHomeworksById(Long homeworkId);
    List<PersonalHomeworkProblemsVO> searchProblemsByHomeworkId(Long homeworkId);
    List<HomeworkProblemsStatusVO> searchProblemsStatusByHomeworkId(Long homeworkId);
    List<SubmissionStatusVO> searchSubmissionStatusesByHomeworkId(int currentPage, Long homeworkId, Boolean type);
    Integer searchSubmissionStatusesCountByHomeworkId(Long homeworkId, Boolean type);
    StatusDetailVO searchSubmissionStatusesById(Long submitId);
    Boolean searchAuthByHomeworkId(Long homeworkId);
    List<Map<String,Object>> searchRankByHomeworkId(Long homeworkId);
}
