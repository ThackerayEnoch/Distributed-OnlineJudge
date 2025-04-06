package com.doj.pojo.dao.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.doj.domain.ProblemTag;
import com.doj.mapper.ProblemTagMapper;
import com.doj.pojo.dao.ProblemTagCacheService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/4/4 16:16
 */
@Service
@Transactional
public class ProblemTagCacheServiceImpl extends ServiceImpl<ProblemTagMapper, ProblemTag> implements ProblemTagCacheService {

}
