package com.doj.pojo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

public interface GroupUserMapper extends BaseMapper<com.doj.pojo.domain.GroupUser> {
    boolean exist(Long contestId, Long userId);
}