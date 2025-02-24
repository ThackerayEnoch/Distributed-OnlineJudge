package com.doj.pojo.dao.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.doj.domain.UserInfo;
import com.doj.mapper.UserInfoMapper;
import com.doj.pojo.dao.UserInfoServiceMapper;
import org.springframework.stereotype.Service;

/**
 * @author ThackerayEnoch
 * @since 2025/2/24 22:22
 */
@Service
public class UserInfoServiceMapperImpl extends ServiceImpl<UserInfoMapper, UserInfo> implements UserInfoServiceMapper {
}
