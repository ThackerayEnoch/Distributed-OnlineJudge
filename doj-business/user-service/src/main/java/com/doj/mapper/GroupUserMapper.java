package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

public interface GroupUserMapper extends BaseMapper<com.doj.domain.GroupUser> {
    List<String> getGroupUsernames(Long id);
}