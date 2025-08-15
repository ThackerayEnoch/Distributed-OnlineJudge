package com.doj.service;

import com.doj.constant.Constants;
import com.doj.constant.RemoteOJConstants;
import com.doj.domain.Language;
import com.doj.strategy.LanguageStrategy;
import com.doj.strategy.impl.AtCoderLanguageStrategy;
import com.doj.strategy.impl.SPOJLanguageStrategy;

import java.util.List;

public class LanguageContext {
    private LanguageStrategy languageStrategy;

    public LanguageContext(LanguageStrategy languageStrategy) {
        this.languageStrategy = languageStrategy;
    }

    public LanguageContext(RemoteOJConstants remoteOJ) {
        switch (remoteOJ) {
            case SPOJ:
                languageStrategy = new SPOJLanguageStrategy();
                break;
            case ATCODER:
                languageStrategy = new AtCoderLanguageStrategy();
                break;
            default:
                throw new RuntimeException("未知的OJ的名字，暂时不支持！");
        }
    }

    public List<Language> buildLanguageList() {
        return languageStrategy.buildLanguageList();
    }

    public String getLanguageNameById(String id) {
        return languageStrategy.getLanguageNameById(id);
    }

    public List<Language> buildLanguageListByIds(List<Language> allLanguageList, List<String> langIdList) {
        return languageStrategy.buildLanguageListByIds(allLanguageList, langIdList);
    }
}
