package com.doj.dao.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.doj.dao.UserAcproblemEntityService;
import com.doj.pojo.domain.UserAcproblem;
import com.doj.pojo.mapper.UserAcproblemMapper;
import org.springframework.stereotype.Service;

/**
 * 接口实现，既常见增删改查
 *
 * @author ThackerayEnoch
 * @since 2025/1/10 16:20
 */
@Service
public class UserAcproblemEntityServiceImpl extends ServiceImpl<UserAcproblemMapper, UserAcproblem> implements UserAcproblemEntityService {
}
