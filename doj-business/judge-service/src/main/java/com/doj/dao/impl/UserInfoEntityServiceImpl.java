package com.doj.dao.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.doj.dao.UserInfoEntityService;
import com.doj.pojo.domain.UserInfo;
import com.doj.pojo.mapper.UserInfoMapper;
import org.springframework.stereotype.Service;

/**
 * 接口实现，既常见增删改查
 *
 * @author ThackerayEnoch
 * @since 2025/1/10 16:20
 */
@Service
public class UserInfoEntityServiceImpl extends ServiceImpl<UserInfoMapper, UserInfo> implements UserInfoEntityService {
}
