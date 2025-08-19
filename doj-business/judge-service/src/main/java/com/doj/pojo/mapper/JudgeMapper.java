package com.doj.pojo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.pojo.domain.Judge;
import com.doj.pojo.domain.JudgeCase;
import com.doj.pojo.dto.StatusDetailJudgeDTO;
import com.doj.pojo.vo.StatusVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface JudgeMapper extends BaseMapper<Judge> {
    List<StatusVO> getStatusPage(@Param("offset") int offset, @Param("limit") int limit,
                                 @Param("contestId") Long contestId, @Param("problemId") Long problemId,
                                 @Param("type") String type, @Param("userId")Long userId, @Param("status") List<Integer> status, @Param("isAdmin") Boolean isAdmin);

    int getStatusCount(@Param("contestId") Long contestId,@Param("problemId") Long problemId,
                                 @Param("type") String type,@Param("userId")Long userId,@Param("status") List<Integer> status,@Param("isAdmin") Boolean isAdmin);
   StatusDetailJudgeDTO getJudgeBySubmitId(@Param("submitId") Long submitId);

    List<JudgeCase> getJudgeCasesBySubmitId(@Param("submitId") Long submitId);


}