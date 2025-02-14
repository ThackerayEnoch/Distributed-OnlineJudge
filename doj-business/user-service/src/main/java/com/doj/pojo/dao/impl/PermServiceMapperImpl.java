package com.doj.pojo.dao.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.doj.domain.Perm;
import com.doj.mapper.PermMapper;
import com.doj.pojo.dao.PermServiceMapper;
import org.springframework.stereotype.Service;

/**
 * @author ThackerayEnoch
 * @since 2025/2/3 14:29
 */
@Service
public class PermServiceMapperImpl extends ServiceImpl<PermMapper, Perm> implements PermServiceMapper {
}
