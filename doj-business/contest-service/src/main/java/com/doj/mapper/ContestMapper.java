package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.Contest;
import com.doj.pojo.bo.AdminHomeworksPageBO;
import com.doj.pojo.vo.HomeworkSummaryVO;

import com.doj.pojo.vo.HomeworksVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author ThackerayEnoch
 */
@Mapper
public interface ContestMapper extends BaseMapper<Contest> {
    List<HomeworksVO> getHomeworks(int offset, int limit, @Param("type") String type, @Param("uid") Long uid, @Param("content") String content, boolean isAdmin);

    Integer getHomeworksCount(@Param("type") String type, @Param("uid") Long uid, @Param("content") String content, boolean isAdmin);

    HomeworkSummaryVO getHomeworkSummary(@Param("id") Long id);
    // AdminContest
    List<AdminHomeworksPageBO> getAdminContests(int offset, int limit, @Param("uid") Long uid,
                                                @Param("searchContent") String searchContent);

    Integer getAdminContestsCount(@Param("uid") Long uid, @Param("searchContent") String searchContent);

    List<Long> getRealTimeSubmitIds(Long contestId);
}