package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.UserIpStrategyEntity;

import java.util.List;

import com.doj.pojo.vo.UserIpStrategyVO;
import org.apache.ibatis.annotations.Param;

public interface UserIpStrategyMapper extends BaseMapper<UserIpStrategyEntity> {
    int batchInsert(@Param("list") List<UserIpStrategyEntity> list);

    List<UserIpStrategyVO> getWhitelists(
            @Param("offset") Integer offset,
            @Param("status") Integer status,
            @Param("content") String content
    );

    Integer getWhitelistsCount(@Param("status") Integer status,
                               @Param("content") String content);
}