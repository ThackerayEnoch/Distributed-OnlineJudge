package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.pojo.bo.ContestEndBO;
import com.doj.pojo.bo.ContestUserUnresolvedBO;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface ContestMapper extends BaseMapper<com.doj.domain.Contest> {


    List<ContestEndBO> loadComingToEndContests();

}