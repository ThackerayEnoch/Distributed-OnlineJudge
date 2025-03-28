package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.common.entity.UserSolvedProblem;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;

/**
 * @author ThackerayEnoch
 */
@Mapper
public interface UserSolvedProblemMapper extends BaseMapper<UserSolvedProblem> {
    @Insert("INSERT INTO user_solved_problem (user_id, problem_id, submit_id, is_solved, create_time, update_time, solved_time) " +
            "VALUES (#{userId}, #{problemId}, #{submitId}, #{isSolved}, #{now}, #{now}, " +
            "CASE WHEN #{isSolved} THEN #{now} ELSE NULL END) " +
            "ON DUPLICATE KEY UPDATE " +
            "submit_id = CASE WHEN #{isSolved} THEN #{submitId} ELSE submit_id END, " +
            "is_solved = #{isSolved}, " +
            "update_time = #{now}, " +
            "solved_time = CASE WHEN #{isSolved} THEN #{now} ELSE solved_time END")
    void insertOrUpdateUserSolved(@Param("userId") Long userId,
                                  @Param("problemId") Long problemId,
                                  @Param("submitId") Long submitId,
                                  @Param("isSolved") boolean isSolved,
                                  @Param("now") Date now);
}