package com.doj.pojo.dao.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.doj.domain.RolePerm;
import com.doj.mapper.RolePermMapper;
import com.doj.pojo.dao.RolePermServiceMapper;
import org.springframework.stereotype.Service;

/**
 * @author ThackerayEnoch
 * @since 2025/2/3 20:05
 */
@Service
public class RolePermServiceMapperImpl extends ServiceImpl<RolePermMapper, RolePerm> implements RolePermServiceMapper {
}
