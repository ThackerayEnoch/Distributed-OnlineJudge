package com.doj.dao.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.doj.dao.ContestRecordEntityService;
import com.doj.pojo.domain.ContestRecord;
import com.doj.pojo.mapper.ContestRecordMapper;
import org.springframework.stereotype.Service;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/1/8 20:26
 */
@Service
public class ContestRecordEntityServiceImpl extends ServiceImpl<ContestRecordMapper, ContestRecord> implements ContestRecordEntityService {
}
