package com.doj.pojo.dao;

import cn.hutool.core.lang.Pair;
import com.doj.domain.Contest;
import com.doj.exception.APIException;

import java.util.List;

/**
 * @author ThackerayEnoch
 */
public interface ProblemCacheService {
    Pair<Boolean, APIException> userAccessCheck(Long problemId, Long contestId, Long userId);

    List<Integer> getLanguages(Long problemId, Long contestId);

    Pair<Boolean, APIException> contestTimeCheck(Long contestId);

    Pair<Boolean, APIException> contestAccessCheck(Long contestId, Long userId);
    Contest contestTimeCache(Long contestId);

    void adminProblemAccessCheck(Long id);

    boolean isCreatorOrCollaborator(Long contestId, Long uid);
}
