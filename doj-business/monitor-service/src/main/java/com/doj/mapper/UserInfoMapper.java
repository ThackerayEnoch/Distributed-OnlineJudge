package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.UserInfo;

/**
 * @author ThackerayEnoch
 */
public interface UserInfoMapper extends BaseMapper<UserInfo> {
    Integer getAllUserCount();
}