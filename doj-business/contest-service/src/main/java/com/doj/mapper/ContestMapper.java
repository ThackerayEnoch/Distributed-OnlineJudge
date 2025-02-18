package com.doj.mapper;

import com.alibaba.fastjson2.JSONObject;
import com.doj.pojo.dto.HomeworkDTO;
import com.doj.pojo.vo.HomeworkSummaryVO;

import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @author ThackerayEnoch
 */
@Mapper
public interface ContestMapper {
    /**
     * 获取全部作业
     */
    List<HomeworkDTO> getHomeworks(int offset, int limit,int userId);
    Integer getHomeworksCount();
    List<HomeworkDTO> searchHomeworks(int offset, int limit ,int userId, String homeworkName, String type);
    Integer searchHomeworksCount(String type, String homeworkName, int userId);
    HomeworkSummaryVO searchHomeworksById(Long homeworkId, int userId);
    JSONObject searchAuthByHomeworkId(Long homeworkId, int userId);
}