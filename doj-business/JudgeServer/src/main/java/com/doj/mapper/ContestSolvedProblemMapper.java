package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.common.entity.ContestSolvedProblem;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;

@Mapper
public interface ContestSolvedProblemMapper extends BaseMapper<ContestSolvedProblem> {
    @Insert("INSERT INTO contest_solved_problem (contest_id, problem_id, solved, total, create_time, update_time) " +
            "VALUES (#{contestId}, #{problemId}, #{solved}, #{total}, #{createTime}, #{updateTime}) " +
            "ON DUPLICATE KEY UPDATE " +
            "solved = solved + #{solved}, total = total + #{total}, update_time = #{updateTime}")
    void insertOrUpdate(@Param("contestId") Long contestId,
                       @Param("problemId") Long problemId,
                       @Param("solved") int solved,
                       @Param("total") int total,
                       @Param("createTime") Date createTime,
                       @Param("updateTime") Date updateTime);
}