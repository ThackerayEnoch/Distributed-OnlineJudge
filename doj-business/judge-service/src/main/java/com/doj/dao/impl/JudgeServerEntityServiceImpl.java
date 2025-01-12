package com.doj.dao.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.doj.dao.JudgeServerEntityService;
import com.doj.pojo.domain.JudgeServer;
import com.doj.pojo.mapper.JudgeServerMapper;
import org.springframework.stereotype.Service;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/1/10 20:35
 */
@Service
public class JudgeServerEntityServiceImpl extends ServiceImpl<JudgeServerMapper, JudgeServer> implements JudgeServerEntityService {
}
