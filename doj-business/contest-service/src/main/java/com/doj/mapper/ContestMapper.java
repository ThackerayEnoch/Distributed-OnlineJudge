package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.Contest;
import com.doj.pojo.bo.AdminContestsPageBO;
import com.doj.pojo.vo.ContestListVO;
import com.doj.pojo.vo.ContestSummaryVO;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * @author ThackerayEnoch
 */
@Mapper
public interface ContestMapper extends BaseMapper<Contest> {
    List<ContestListVO> getContestList(int offset, int limit, @Param("type") String type, @Param("uid") Long uid, @Param("content") String content, boolean isAdmin);

    Integer getContestListCount(@Param("type") String type, @Param("uid") Long uid, @Param("content") String content, boolean isAdmin);

    ContestSummaryVO getHomeworkSummary(@Param("id") Long id);
    // AdminContest
    List<AdminContestsPageBO> getAdminContests(int offset, int limit, @Param("uid") Long uid,
                                               @Param("searchContent") String searchContent);

    Integer getAdminContestsCount(@Param("uid") Long uid, @Param("searchContent") String searchContent);

    List<Long> getRealTimeSubmitIds(Long contestId);

    List<ContestListVO> searchContestListStatic(@Param("content")String content);

    List<ContestListVO> searchContestListUserData(@Param("type")String type, @Param("content")String content,@Param("uid") Long uid,@Param("page") Integer page,@Param("isAdmin") boolean isAdmin);

    Set<Long> getContestCollaborators(Long contestId);
}