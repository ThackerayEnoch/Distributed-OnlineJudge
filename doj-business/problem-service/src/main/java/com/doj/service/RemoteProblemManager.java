package com.doj.service;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.doj.constant.RemoteOJConstants;
import com.doj.domain.*;
import com.doj.mapper.*;
import com.doj.pojo.bo.RemoteProblemInfoBO;
import com.doj.pojo.dao.ProblemLanguageEntityMapper;
import com.doj.strategy.ProblemStrategy;
import com.doj.strategy.impl.HDUProblemStrategy;
import com.doj.strategy.impl.POJProblemStrategy;
import com.doj.util.AuthUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/15 10:50
 */
@Component
@RequiredArgsConstructor
public class RemoteProblemManager {
    private final ProblemLanguageEntityMapper problemLanguageEntityMapper;
    private final LabelsMapper labelsMapper;
    private final AdminTagService adminTagService;
    private final ProblemTagMapper problemTagMapper;
    private ProblemStrategy problemStrategy;

    private final ProblemMapper problemMapper;
    private final LanguageMapper languageMapper;

    public RemoteProblemInfoBO getProblemInfo(String OJName, String problemId) throws Exception {
        switch (OJName) {
            case "HDU":
                problemStrategy = new HDUProblemStrategy();
                break;
            case "POJ":
                problemStrategy = new POJProblemStrategy();
                break;

            default:
                throw new Exception("未知的OJ的名字，暂时不支持！");
        }
        Long uid = AuthUtils.getLoginUserId();
        try {
            return problemStrategy.getProblemInfo(problemId, uid);
        } catch (IllegalStateException e) {
            return null;
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public Problem adminAddOtherOJProblem(RemoteProblemInfoBO remoteProblemInfo, String OJName) {

        Problem problem = remoteProblemInfo.getProblem();
        int addProblemResult = problemMapper.insert(problem);
        // 为新的其它oj题目添加对应的language
        QueryWrapper<Language> languageQueryWrapper = new QueryWrapper<>();
        if ("GYM".equals(OJName)) {
            languageQueryWrapper.eq("oj", "CF");
        } else {
            languageQueryWrapper.eq("oj", OJName);
        }
        List<Language> OJLanguageList = languageMapper.selectList(languageQueryWrapper);
        List<ProblemLanguage> problemLanguageList = new LinkedList<>();
        if (!CollectionUtil.isEmpty(remoteProblemInfo.getLangIdList())) {
            LanguageContext languageContext = new LanguageContext(remoteProblemInfo.getRemoteOJ());
            List<Language> languageList = languageContext.buildLanguageListByIds(OJLanguageList, remoteProblemInfo.getLangIdList());
            for (Language language : languageList) {
                problemLanguageList.add(new ProblemLanguage().setPid(problem.getId()).setLid(language.getId()));
            }
        } else {
            for (Language language : OJLanguageList) {
                problemLanguageList.add(new ProblemLanguage().setPid(problem.getId()).setLid(language.getId()));
            }
        }
        boolean addProblemLanguageResult = problemLanguageEntityMapper.saveOrUpdateBatch(problemLanguageList);
        List<Long> tagIds = adminTagService.importConvertTags(remoteProblemInfo.getTagList());
        List<ProblemTag> problemTagList = new LinkedList<>();
        if (!CollectionUtils.isEmpty(tagIds) && problem.getId() != null) {
            for (Long id : tagIds) {
                ProblemTag problemTag = ProblemTag.builder()
                        .problemId(problem.getId())
                        .labelId(id)
                        .createTime(new Date())
                        .build();
                problemTagList.add(problemTag);
            }
            problemTagMapper.insert(problemTagList);
        }


        if (addProblemResult > 0 && addProblemLanguageResult) {
            return problem;
        } else {
            return null;
        }
    }
}
