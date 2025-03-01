package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.LogError;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface LogErrorMapper extends BaseMapper<LogError> {
}