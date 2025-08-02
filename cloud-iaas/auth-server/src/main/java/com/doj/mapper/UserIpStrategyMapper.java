package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.model.UserIpStrategy;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author ThackerayEnoch
 */
@Mapper
public interface UserIpStrategyMapper extends BaseMapper<com.doj.domain.UserIpStrategy> {
    UserIpStrategy getUserIpStrategyById(@Param("id") Long id);
    UserIpStrategy getUserIpStrategyByUsername(@Param("username") String username);
}