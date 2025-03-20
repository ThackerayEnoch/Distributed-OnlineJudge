package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.IssueLabel;

import java.util.List;

public interface IssueLabelMapper extends BaseMapper<IssueLabel> {
    List<String> getIssueLabels(Long id);
}