package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.ContestProblem;
import com.doj.pojo.bo.AdminContestProblemBO;
import com.doj.pojo.dto.AdminProblemDisplay;
import com.doj.pojo.vo.AdminAllProblemVO;
import com.doj.pojo.vo.AdminProblemVO;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.doj.pojo.vo.HomeworkProblemsVO;

@Mapper
public interface ContestProblemMapper extends BaseMapper<ContestProblem> {
    Integer getAdminHomeworkProblemsCount(@Param("uid") Long uid, @Param("content") String content,
                                          @Param("type") String type,@Param("tagIds") List<Long> tagIds);

    List<AdminAllProblemVO> getAdminHomeworkAllProblems(@Param("limit") Integer limit, @Param("offset") Integer offset,
                                                        @Param("uid") Long uid, @Param("content") String content,
                                                        @Param("type") String type, @Param("tagIds") List<Long> tagIds);

    List<AdminProblemVO> getAdminHomeworkProblems(Long contestId);

    List<AdminContestProblemBO> getAdminContestProblems(Long contestId);

    List<HomeworkProblemsVO> searchProblemsByHomeworkId(@Param("homeworkId") Long homeworkId, @Param("userId") Long userId);

    List<AdminProblemDisplay> selectProblems(Long id);
}