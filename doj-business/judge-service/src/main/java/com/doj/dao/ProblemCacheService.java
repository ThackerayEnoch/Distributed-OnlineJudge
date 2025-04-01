package com.doj.dao;

import cn.hutool.core.lang.Pair;
import com.doj.exception.APIException;
import com.doj.pojo.domain.Contest;
import org.springframework.cache.annotation.Cacheable;

import java.util.List;

/**
 * @author ThackerayEnoch
 */
public interface ProblemCacheService {
    Pair<Boolean, APIException> userAccessCheck(Long problemId, Long contestId, Long userId);

    List<Integer> getLanguages(Long problemId, Long contestId);

    Pair<Boolean, APIException> contestTimeCheck(Long contestId);

    @Cacheable(value = "contestTimeCache", key = "#contestId")
    Contest contestTimeCache(Long contestId);

    Pair<Boolean, APIException> contestAccessCheck(Long contestId, Long userId);
}
