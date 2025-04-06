package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.Labels;
import com.doj.pojo.vo.TagVO;

import java.util.List;

public interface LabelsMapper extends BaseMapper<com.doj.domain.Labels> {
    List<TagVO> getTagsByPid(Long id);

    List<Labels> getAdminAllTags(String content);
}