package com.doj.pojo.dao.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.doj.domain.Labels;
import com.doj.mapper.LabelsMapper;
import com.doj.pojo.dao.LabelsMapperService;
import lombok.extern.slf4j.XSlf4j;
import org.springframework.stereotype.Service;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/13 10:12
 */
@Service
public class LabelsMapperServiceImpl extends ServiceImpl<LabelsMapper, Labels> implements LabelsMapperService {
}
