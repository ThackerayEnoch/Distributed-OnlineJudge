package com.doj.dao.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.doj.common.entity.Problem;
import com.doj.dao.ProblemEntityService;
import com.doj.mapper.ProblemMapper;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author Himit_ZH
 * @since 2020-10-23
 */
@Service
public class ProblemEntityServiceImpl extends ServiceImpl<ProblemMapper, Problem> implements ProblemEntityService {

}
