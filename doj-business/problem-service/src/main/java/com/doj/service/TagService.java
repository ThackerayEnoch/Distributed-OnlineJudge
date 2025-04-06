package com.doj.service;

import com.doj.pojo.vo.TagVO;

import java.util.List;

public interface TagService {
    List<TagVO> getTags(Long id);
     List<TagVO> getTags();
}
