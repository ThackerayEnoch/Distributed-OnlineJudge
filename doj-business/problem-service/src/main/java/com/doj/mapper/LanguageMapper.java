package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.Language;

public interface LanguageMapper extends BaseMapper<Language> {
    int deleteByPrimaryKey(Long id);

    int insert(Language record);

    int insertSelective(Language record);

    Language selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(Language record);

    int updateByPrimaryKey(Language record);
}