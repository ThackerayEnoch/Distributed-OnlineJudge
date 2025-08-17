package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.UserSolvedProblem;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
@Mapper
public interface UserSolvedProblemMapper extends BaseMapper<UserSolvedProblem> {
    int updateBatch(@Param("list") List<UserSolvedProblem> list);
}