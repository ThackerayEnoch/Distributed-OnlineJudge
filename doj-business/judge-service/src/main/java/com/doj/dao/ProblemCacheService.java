package com.doj.dao;

import com.doj.pojo.domain.Contest;
import com.doj.pojo.domain.Problem;

import java.util.List;

/**
 * @author ThackerayEnoch
 */
public interface ProblemCacheService {
    List<Integer> getLanguages(Long problemId, Long contestId);
    Problem problemPermissionCache(Long problemId);
    Boolean problemExistTestCase(Long problemId);
    Contest contestStaticSimpleInfoCache(Long contestId);
    void contestAccessCheck(Long contestId, Long userId);
    void problemAccessCheck(Long problemId, Long userId);

}
