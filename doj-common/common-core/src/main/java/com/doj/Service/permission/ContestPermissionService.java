package com.doj.Service.permission;

import com.doj.model.PermissionResult;

/**
 * 比赛权限校验
 * @author ThackerayEnoch
 * @since 2025/4/30 09:23
 **/
public interface ContestPermissionService {
    /**
     * 判断用户是否有比赛访问权限
     * @param userId 用户ID
     * @param contestId 比赛ID
     * @return 是否有访问权限
     */
    PermissionResult hasContestAccess(Long userId, Long contestId);
    /**
     * 判断用户是否有比赛管理员权限
     * @param userId 用户ID
     * @param contestId 比赛ID
     * @return 是否有管理员权限
     */
    PermissionResult isContestCreatorOrCollaborator(Long userId, Long contestId);
    /**
     * 判断比赛是否在比赛时间内
     * @param contestId 比赛ID
     * @return 是否在比赛时间内
     */
    PermissionResult isContestTimeAccessible(Long contestId);
    /**
     * 判断比赛被设置为是否可访问(公开隐藏)
     * @param contestId 比赛ID
     * @return 是否可访问
     */
    PermissionResult isContestHide(Long contestId);
}
