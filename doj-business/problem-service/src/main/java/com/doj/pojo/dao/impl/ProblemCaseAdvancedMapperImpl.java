package com.doj.pojo.dao.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.doj.domain.ProblemCase;
import com.doj.mapper.ProblemCaseMapper;
import com.doj.pojo.dao.ProblemCaseAdvancedMapper;
import org.springframework.stereotype.Service;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/2/12 19:31
 */
@Service
public class ProblemCaseAdvancedMapperImpl extends ServiceImpl<ProblemCaseMapper,ProblemCase> implements ProblemCaseAdvancedMapper {
}
