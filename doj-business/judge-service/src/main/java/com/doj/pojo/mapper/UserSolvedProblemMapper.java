package com.doj.pojo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.pojo.domain.UserSolvedProblem;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface UserSolvedProblemMapper extends BaseMapper<UserSolvedProblem> {
    int updateBatch(@Param("list") List<UserSolvedProblem> list);
}