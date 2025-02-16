package com.doj.pojo.dao.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.doj.domain.ContestUser;
import com.doj.mapper.ContestUserMapper;
import com.doj.pojo.dao.ContestUsersMapperService;
import org.springframework.stereotype.Service;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/2/15 16:13
 */
@Service
public class ContestUsersMapperServiceImpl extends ServiceImpl<ContestUserMapper, ContestUser> implements ContestUsersMapperService {
}
