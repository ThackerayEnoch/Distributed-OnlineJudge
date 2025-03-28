package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

public interface GroupUserMapper extends BaseMapper<com.doj.domain.GroupUser> {
    boolean exist(Long contestId, Long userId);
}