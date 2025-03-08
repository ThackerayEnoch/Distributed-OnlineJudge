package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.Contest;
import com.doj.pojo.bo.AdminHomeworksPageBO;
import com.alibaba.fastjson2.JSONObject;
import com.doj.pojo.dto.HomeworkDTO;
import com.doj.pojo.vo.HomeworkSummaryVO;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.security.core.parameters.P;

import java.util.List;

/**
 * @author ThackerayEnoch
 */
@Mapper
public interface ContestMapper extends BaseMapper<Contest> {
    /**
     * 获取全部作业
     */
    List<HomeworkDTO> getHomeworks(int offset, int limit,int userId);
    Integer getHomeworksCount();
    List<HomeworkDTO> searchHomeworks(int offset, int limit ,int userId, String homeworkName, String type);
    Integer searchHomeworksCount(String type, String homeworkName, int userId);
    HomeworkSummaryVO searchHomeworksById(Long homeworkId, int userId);
    List<PersonalHomeworkProblemsVO> searchProblemsByHomeworkId(Long homeworkId, int userId);
    List<HomeworkProblemsStatusVO> searchProblemsStatusByHomeworkId(Long homeworkId);

    // AdminContest
    List<AdminHomeworksPageBO> getAdminContests(int offset, int limit, @Param("uid") Long uid, @Param("searchContent") String searchContent);
    Integer getAdminContestsCount(@Param("uid") Long uid,@Param("searchContent") String searchContent);
    JSONObject searchAuthByHomeworkId(Long homeworkId, int userId);
}