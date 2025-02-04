package com.doj.service;

import com.doj.pojo.vo.HomeworkProblemVO;
import com.doj.pojo.vo.HomeworksVO;

import java.util.List;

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
    HomeworksVO searchHomeworksById(Long homeworkId);
    List<HomeworkProblemVO> searchProblemsByHomeworkId(Long homeworkId);
}
