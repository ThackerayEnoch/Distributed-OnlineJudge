package com.doj.dao.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.doj.dao.ProblemEntityService;
import com.doj.pojo.domain.Problem;
import com.doj.pojo.mapper.ProblemMapper;
import org.springframework.stereotype.Service;

/**
 * 接口实现，既常见增删改查
 *
 * @author ThackerayEnoch
 * @since 2025/1/10 16:20
 */
@Service
public class ProblemEntityServiceImpl extends ServiceImpl<ProblemMapper, Problem> implements ProblemEntityService {
}
