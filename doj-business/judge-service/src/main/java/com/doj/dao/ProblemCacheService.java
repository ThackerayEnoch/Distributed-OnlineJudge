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
    List<Integer> getLanguages(Long problemId, Long contestId);
    Problem problemPermissionCache(Long problemId);
    Boolean problemExistTestCase(Long problemId);
}
