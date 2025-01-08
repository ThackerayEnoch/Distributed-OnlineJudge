package com.doj.mapper;

import com.doj.pojo.vo.ProblemAndStatisticsVO;
import com.doj.pojo.vo.ProblemVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author ThackerayEnoch
 * @since 2025/1/2 14:28
 */
@Mapper
public interface ProblemMapper {
    List<ProblemAndStatisticsVO> getProblemsPage(@Param("offset") int offset, @Param("limit") int limit);
    int getProblemsCount();
    ProblemVO getProblemById(@Param("problemId") Long problemId);
}