package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.ContestUserSolved;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface ContestUserSolvedMapper extends BaseMapper<ContestUserSolved> {
    int updateBatch(@Param("list") List<ContestUserSolved> list);
}