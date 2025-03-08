package com.doj.pojo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.pojo.domain.ContestUserSolved;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface ContestUserSolvedMapper extends BaseMapper<ContestUserSolved> {
    int updateBatch(@Param("list") List<ContestUserSolved> list);
}