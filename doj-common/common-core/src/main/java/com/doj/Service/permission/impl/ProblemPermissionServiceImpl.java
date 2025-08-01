package com.doj.Service.permission.impl;

import com.doj.Service.permission.ProblemPermissionService;
import com.doj.enums.impl.ContestStatusEnum;
import com.doj.enums.impl.ProblemEnum;
import com.doj.exception.APIException;
import com.doj.mapper.PermissionMapper;
import com.doj.model.PermissionResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/**
 * @author ThackerayEnoch
 * @since 2025/4/30 13:49
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProblemPermissionServiceImpl implements ProblemPermissionService {

    private final PermissionMapper permissionMapper;

    /**
     * 判断用户是否有题目访问权限
     *
     * @param userId    用户ID
     * @param problemId 题目ID
     * @return 是否有访问权限
     */
    @Override
    @Cacheable(value = "problemAccess", key = "#problemId + '_' + #userId")
    public PermissionResult hasProblemAccess(Long userId, Long problemId) {
        PermissionResult result = new PermissionResult();
        if (!permissionMapper.isProblemVisible(problemId)) {
            result.setHasAccess(false);
            result.setException(new APIException(ProblemEnum.PROBLEM_NOT_FOUND));
            return result;
        }
        return result.setHasAccess(true);
    }

    /**
     * 判断题目是否已被使用
     *
     * @param problemId 题目ID
     * @return 是否已被使用
     */
    @Override
    @Cacheable(value = "problemHasUsed", key = "#problemId")
    public PermissionResult hasProblemUsed(Long problemId) {
        PermissionResult result = new PermissionResult();
        if(!permissionMapper.hasProblemUsed(problemId)){
            result.setHasAccess(false);
            result.setException(new APIException(ContestStatusEnum.CONTEST_PROBLEM_USED));
            return result;
        }
        return result.setHasAccess(true);
    }

    /**
     * 判断用户是否有题目管理员权限
     *
     * @param userId    用户ID
     * @param problemId 题目ID
     * @return 是否有管理员权限
     */
    @Override
    @Cacheable(value = "problemAdminAccess", key = "#problemId + '_' + #userId")
    public PermissionResult hasProblemAdminAccess(Long userId, Long problemId) {
        PermissionResult result = new PermissionResult();
        if(!permissionMapper.isCreator(userId, problemId)){
            result.setHasAccess(false);
            result.setException(new APIException(ProblemEnum.PROBLEM_ACCESS_DENIED));
            return result;
        }
        return result.setHasAccess(true);
    }
}
