package com.doj.pojo.dao;

import cn.hutool.core.lang.Pair;
import com.doj.domain.Contest;
import com.doj.domain.Problem;
import com.doj.exception.APIException;
import com.doj.pojo.bo.ProblemStatBO;
import com.doj.pojo.vo.ProblemAndStatisticsVO;
import com.doj.pojo.vo.ProblemVO;

import java.util.List;

/**
 * @author ThackerayEnoch
 */
public interface ProblemCacheService {

    List<Integer> getLanguages(Long problemId, Long contestId);

    ProblemVO getProblemCache(Long problemId);

    void adminProblemAccessCheck(Long id);

    ProblemStatBO getStatisticsCache(Long problemId, Long contestId);
    List<ProblemAndStatisticsVO> loadSearchProblemListStaticInfo(String content);
}
