package com.doj.dao.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.doj.dao.JudgeEntityService;
import com.doj.pojo.domain.Judge;
import com.doj.pojo.mapper.JudgeMapper;
import org.springframework.stereotype.Service;


/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/1/8 20:03
 */
@Service
public class JudgeEntityServiceImpl extends ServiceImpl<JudgeMapper, Judge> implements JudgeEntityService  {

}