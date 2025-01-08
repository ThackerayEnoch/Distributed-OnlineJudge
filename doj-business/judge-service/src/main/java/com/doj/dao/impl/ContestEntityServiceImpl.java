package com.doj.dao.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.doj.dao.ContestEntityService;
import com.doj.pojo.domain.Contest;
import com.doj.pojo.mapper.ContestMapper;
import org.springframework.stereotype.Service;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/1/8 20:14
 */
@Service
public class ContestEntityServiceImpl extends ServiceImpl<ContestMapper, Contest> implements ContestEntityService {
}
