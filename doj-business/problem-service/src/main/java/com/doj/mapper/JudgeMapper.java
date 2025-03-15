package com.doj.mapper;

import com.doj.domain.JudgeCase;
import com.doj.pojo.dto.StatusDetailJudgeDTO;
import com.doj.pojo.vo.StatusVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 判题状态表Mapper
 *
 * @author ThackerayEnoch
 * @since 2025/1/3 20:29
 **/
@Mapper
public interface JudgeMapper {
    List<StatusVO> getStatusPage(@Param("offset") int offset, @Param("limit") int limit,
                                 @Param("contestId") Long contestId,@Param("problemId") Long problemId,
                                 @Param("type") String type,@Param("userId")Long userId,@Param("status") List<Integer> status,@Param("isAdmin") Boolean isAdmin);

    int getStatusCount(@Param("contestId") Long contestId,@Param("problemId") Long problemId,
                                 @Param("type") String type,@Param("userId")Long userId,@Param("status") List<Integer> status,@Param("isAdmin") Boolean isAdmin);
   StatusDetailJudgeDTO getJudgeBySubmitId(@Param("submitId") Long submitId);

    List<JudgeCase> getJudgeCasesBySubmitId(@Param("submitId") Long submitId);
}