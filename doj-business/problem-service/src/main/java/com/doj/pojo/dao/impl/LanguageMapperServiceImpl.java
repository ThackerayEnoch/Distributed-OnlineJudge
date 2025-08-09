package com.doj.pojo.dao.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.doj.domain.Language;
import com.doj.mapper.LanguageMapper;
import com.doj.pojo.dao.LanguageMapperService;
import org.springframework.stereotype.Service;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/9 15:43
 */
@Service
public class LanguageMapperServiceImpl extends ServiceImpl<LanguageMapper, Language> implements  LanguageMapperService {
}
