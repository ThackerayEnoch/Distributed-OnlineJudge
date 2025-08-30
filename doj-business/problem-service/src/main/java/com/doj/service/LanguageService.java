package com.doj.service;

import com.doj.enums.LanguageType;
import com.doj.pojo.vo.LanguageVO;

import java.util.List;

public interface LanguageService {

    /**
     * 获取所有语言
     *
     * @return 语言列表
     */
    List<LanguageVO> getAllLanguages();

    List<LanguageVO> getLanguagesByType(LanguageType type);
}
