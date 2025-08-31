package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.Problem;
import com.doj.pojo.bo.AdminProblemBO;
import com.doj.pojo.vo.ProblemAndStatisticsVO;
import com.doj.pojo.vo.ProblemAndTagVO;
import com.doj.pojo.vo.ProblemVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface ProblemMapper extends BaseMapper<Problem> {
    // Problem Module
    List<ProblemAndStatisticsVO> getProblemsPage(@Param("offset") int offset, @Param("content") String content,
                                                 @Param("limit") int limit, @Param("userId") long userId,
                                                 @Param("tagIds") List<Long> tagIds);

    int getProblemsCount(@Param("content") String content, @Param("tagIds") List<Long> tagIds);

    ProblemVO getProblemById(@Param("id") Long id);

    // Admin Problem Module
    List<AdminProblemBO> getAdminProblems(@Param("offset") int offset, @Param("limit") int limit, @Param("uid") long uid, @Param("own") boolean own, @Param("auth") int auth, @Param("content") String content);

    int getAdminProblemsCount(@Param("uid") long uid, @Param("own") boolean own, @Param("auth") int auth, @Param("content") String content);

    int getTotalProblems();

    List<ProblemAndTagVO> getProblemsAndTags(@Param("offset") int offset, @Param("limit") int limit, @Param("uid") long uid, @Param("own") boolean own, @Param("auth") int auth, @Param("content") String content);

    List<ProblemAndStatisticsVO> loadSearchProblemStaticInfo(@Param("content") String content);
}