package com.doj.dao.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.doj.common.entity.ProblemCase;
import com.doj.dao.ProblemCaseEntityService;
import com.doj.mapper.ProblemCaseMapper;
import org.springframework.stereotype.Service;

/**
 * @Author: Himit_ZH
 * @Date: 2020/12/14 19:59
 * @Description:
 */
@Service
public class ProblemCaseEntityServiceImpl extends ServiceImpl<ProblemCaseMapper, ProblemCase> implements ProblemCaseEntityService {
}