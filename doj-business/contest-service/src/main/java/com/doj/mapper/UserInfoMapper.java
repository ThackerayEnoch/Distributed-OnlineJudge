package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.UserInfo;
import com.doj.pojo.vo.AdminParseUsers;

import java.util.List;

public interface UserInfoMapper extends BaseMapper<UserInfo> {

    List<AdminParseUsers> getCollaborators(String content);
}