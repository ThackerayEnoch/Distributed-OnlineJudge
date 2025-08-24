package com.doj.service.permission;

import com.doj.model.PermissionResult;

/**
 * 题目权限管理
 *
 * @author ThackerayEnoch
 * @since 2025/4/30 13:49
 **/
public interface ProblemPermissionService {
    /**
     * 判断用户是否有题目访问权限
     *
     * @param userId    用户ID
     * @param problemId 题目ID
     * @return 是否有访问权限
     */
    PermissionResult hasProblemAccess(Long userId, Long problemId);

    /**
     * 判断题目是否已被使用
     *
     * @param problemId 题目ID
     * @return 是否已被使用
     */
    PermissionResult hasProblemUsed(Long problemId);

    /**
     * 判断用户是否有题目管理员权限
     *
     * @param userId    用户ID
     * @param problemId 题目ID
     * @return 是否有管理员权限
     */
    PermissionResult hasProblemAdminAccess(Long userId, Long problemId);

}
