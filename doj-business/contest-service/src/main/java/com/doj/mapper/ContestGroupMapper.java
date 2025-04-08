package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.ContestGroup;

import java.util.List;

import org.apache.ibatis.annotations.Param;

public interface ContestGroupMapper extends BaseMapper<ContestGroup> {
    int batchInsert(@Param("list") List<ContestGroup> list);
}