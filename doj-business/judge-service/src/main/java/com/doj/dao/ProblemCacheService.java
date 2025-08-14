package com.doj.dao;

import cn.hutool.core.lang.Pair;
import com.doj.exception.APIException;
import com.doj.pojo.domain.Contest;
import com.doj.pojo.domain.Problem;
import org.springframework.cache.annotation.Cacheable;

import java.util.List;

/**
 * @author ThackerayEnoch
 */
public interface ProblemCacheService {
    Pair<Boolean, APIException> userAccessCheck(Long problemId, Long contestId, Long userId);

    List<Integer> getLanguages(Long problemId, Long contestId);

    Pair<Boolean, APIException> contestTimeCheck(Long contestId);

    Problem problemPermissionCache(Long problemId);

    Boolean problemExistTestCase(Long problemId);

    Contest contestTimeCache(Long contestId);

    Pair<Boolean, APIException> contestAccessCheck(Long contestId, Long userId);
}
