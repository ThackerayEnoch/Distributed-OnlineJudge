package com.doj.mapper;

import com.doj.dto.ProblemAndStatisticsDTO;
import com.doj.dto.ProblemDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author ThackerayEnoch
 * @since 2025/1/2 14:28
 */
@Mapper
public interface ProblemMapper {
    List<ProblemAndStatisticsDTO> getProblemsPage(@Param("offset") int offset, @Param("limit") int limit);
    int getProblemsCount();
    ProblemDTO getProblemById(@Param("problemId") Long problemId);
}