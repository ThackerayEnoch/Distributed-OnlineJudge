package com.doj.pojo.dao.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.doj.domain.UserIpWhitelist;
import com.doj.mapper.UserIpWhitelistMapper;
import com.doj.pojo.dao.UserInfoServiceMapper;
import com.doj.pojo.dao.UserIpWhitelistMapperService;
import org.springframework.stereotype.Service;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/1 23:03
 */
@Service
public class UserIpWhitelistMapperServiceImpl extends ServiceImpl<UserIpWhitelistMapper, UserIpWhitelist> implements UserIpWhitelistMapperService {
}
