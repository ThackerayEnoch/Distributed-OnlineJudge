package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.ContestUser;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ContestUserMapper extends BaseMapper<ContestUser> {
}