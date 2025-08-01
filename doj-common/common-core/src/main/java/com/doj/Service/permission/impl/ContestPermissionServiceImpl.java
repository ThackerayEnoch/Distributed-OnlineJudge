package com.doj.Service.permission.impl;

import com.doj.Service.permission.ContestPermissionService;
import com.doj.domain.PermContest;
import com.doj.domain.PermUser;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.enums.impl.ContestStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.PermissionMapper;
import com.doj.model.PermissionResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/**
 * @author ThackerayEnoch
 * @since 2025/4/30 09:24
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ContestPermissionServiceImpl implements ContestPermissionService {

    private final PermissionMapper permissionMapper;

    /**
     * 判断用户是否有比赛访问权限
     *
     * @param userId    用户ID
     * @param contestId 比赛ID
     * @return 是否有访问权限
     */
    @Override
    @Cacheable(value = "contestAccess", key = "#contestId + '_' + #userId")
    public PermissionResult hasContestAccess(Long userId, Long contestId) {
        PermissionResult result = new PermissionResult();
        if (ObjectUtils.isEmpty(userId) || ObjectUtils.isEmpty(contestId)) {
            return result.setException(new APIException(CommonStatusEnum.BAD_REQUEST, "参数不可为空!"));
        }
        PermUser user = permissionMapper.loadUserAccess(userId, contestId);
        result.setHasAccess(user.hasAccess());
        if (!user.hasAccess()) {
            result.setException(new APIException(ContestStatusEnum.CONTEST_ACCESS_DENIED, "禁止访问!"));
        }
        return result;
    }

    /**
     * 判断用户是否有比赛管理员权限
     *
     * @param userId    用户ID
     * @param contestId 比赛ID
     * @return 是否有管理员权限
     */
    @Override
    @Cacheable(value = "contestAdminAccess", key = "#contestId + '_' + #userId")
    public PermissionResult isContestCreatorOrCollaborator(Long userId, Long contestId) {
        PermissionResult result = new PermissionResult();
        if (ObjectUtils.isEmpty(userId) || ObjectUtils.isEmpty(contestId)) {
            return result.setException(new APIException(CommonStatusEnum.BAD_REQUEST, "参数不可为空!"));
        }
        if (!permissionMapper.isCreatorOrCollaborator(contestId, userId)) {
            result.setHasAccess(false);
            result.setException(new APIException(ContestStatusEnum.CONTEST_ACCESS_DENIED, "禁止访问!"));
            return result;
        }
        return result.setHasAccess(true);
    }

    /**
     * 判断比赛是否在比赛时间内
     *
     * @param userId    用户ID, 特殊用户如创建者,协助者,高阶管理员可直接访问。
     * @param contestId 比赛ID
     * @return 是否在比赛时间内
     */
    @Override
    public PermissionResult isContestTimeAccessible(Long contestId) {
        PermissionResult result = new PermissionResult();
        if (ObjectUtils.isEmpty(contestId)) {
            return result.setException(new APIException(CommonStatusEnum.BAD_REQUEST, "参数不可为空!"));
        }
        if (!permissionMapper.contestTimeCheck(contestId)) {
            result.setHasAccess(false);
            result.setException(new APIException(ContestStatusEnum.CONTEST_NOT_START));
            return result;
        }
        return result.setHasAccess(true);
    }

    /**
     * 判断比赛被设置为是否可访问(公开隐藏)
     *
     * @param contestId 比赛ID
     * @return 是否可访问
     */
    @Override
    @Cacheable(value = "contestIsHide", key = "#contestId")
    public PermissionResult isContestHide(Long contestId) {
        PermissionResult result = new PermissionResult();
        if (ObjectUtils.isEmpty(contestId)) {
            return result.setException(new APIException(CommonStatusEnum.BAD_REQUEST, "参数不可为空!"));
        }
        PermContest contest = permissionMapper.loadContestAccess(contestId);
        if (ObjectUtils.isEmpty(contest) || contest.getVisible() != 1) {
            result.setHasAccess(false);
            result.setException(new APIException(ContestStatusEnum.CONTEST_NOT_EXIST));
            return result;
        }
        return result.setHasAccess(true);
    }
}
