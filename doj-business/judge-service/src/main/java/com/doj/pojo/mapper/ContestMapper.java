package com.doj.pojo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.pojo.domain.Contest;
import com.doj.pojo.vo.ContestVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ContestMapper extends BaseMapper<Contest> {
    List<ContestVO> searchContest(@Param("content") String content);
}