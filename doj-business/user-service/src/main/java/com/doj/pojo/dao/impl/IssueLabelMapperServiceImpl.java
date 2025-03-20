package com.doj.pojo.dao.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.doj.domain.IssueLabel;
import com.doj.mapper.IssueLabelMapper;
import com.doj.pojo.dao.IssueLabelMapperService;
import org.springframework.stereotype.Service;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/3/18 15:17
 */
@Service
public class IssueLabelMapperServiceImpl extends ServiceImpl<IssueLabelMapper, IssueLabel> implements IssueLabelMapperService {
}
