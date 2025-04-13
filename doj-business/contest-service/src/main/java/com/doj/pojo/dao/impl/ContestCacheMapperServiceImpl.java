package com.doj.pojo.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.doj.constant.JudgeConstants;
import com.doj.domain.*;
import com.doj.enums.impl.ContestStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.*;
import com.doj.pojo.dao.ContestCacheMapperService;
import com.doj.pojo.vo.HomeworkSummaryVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.BoundHashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author ThackerayEnoch
 * @since 2025/3/8 21:59
 */
@Service
@Transactional
@RequiredArgsConstructor
public class ContestCacheMapperServiceImpl extends ServiceImpl<ContestMapper, Contest> implements ContestCacheMapperService {
    private final ContestUserMapper contestUserMapper;
    private final ContestProblemMapper contestProblemMapper;
    private final ContestMapper contestMapper;
    private final UserInfoMapper userInfoMapper;
    private final ContestRecordMapper contestRecordMapper;
    private final GroupUserMapper groupUserMapper;
    private final RedisTemplate<String, ContestRecord> redisTemplate;

    private static final String CONTEST_RECORD_CACHE_PREFIX = "contest:records:";
    private final ContestGroupMapper contestGroupMapper;
    private final ContestCollaboratorMapper contestCollaboratorMapper;


    @Override
    @Cacheable(value = "contestUserAccess", key = "#contestId+':'+#uid")
    public Boolean contestUserAccessCheck(Long contestId, Long uid) {
        Contest contest = contestMapper.selectOne(new LambdaQueryWrapper<Contest>()
                .eq(Contest::getId, contestId)
                .select(Contest::getGroupId, Contest::getId, Contest::getUid));
        if (ObjectUtils.isEmpty(contest)) {
            throw new APIException(ContestStatusEnum.CONTEST_NOT_EXIST);
        }
        boolean isGroupAccess = false;
        // 用户组校验
        List<Long> groupIds = contestGroupMapper.selectList(new LambdaQueryWrapper<ContestGroup>()
                        .eq(ContestGroup::getContestId, contestId)
                        .select(ContestGroup::getGroupId))
                .stream()
                .map(ContestGroup::getGroupId)
                .toList();
        if (ObjectUtils.isNotEmpty(groupIds)) {
            if (groupUserMapper.exists(new LambdaQueryWrapper<GroupUser>()
                    .in(GroupUser::getGroupId, groupIds)
                    .eq(GroupUser::getUserId, uid))) {
                isGroupAccess = true;
            }
        }
        return isGroupAccess || contestUserMapper.exists(new LambdaQueryWrapper<ContestUser>()
                .eq(ContestUser::getContestId, contestId)
                .eq(ContestUser::getUserId, uid));
    }

    @Override
    @Cacheable(value = "contestInfo", key = "#contestId")
    public HomeworkSummaryVO contestStaticInfoCache(Long contestId) {
        return contestMapper.getHomeworkSummary(contestId);
    }

    @Override
    @Cacheable(value = "contestProblem", key = "#contestId")
    public List<ContestProblem> contestProblemCache(Long contestId) {
        return contestProblemMapper.selectList(new LambdaQueryWrapper<ContestProblem>()
                .eq(ContestProblem::getContestId, contestId)
                .select(ContestProblem::getProblemId, ContestProblem::getDisplayId));
    }

    @Override
    @Cacheable(value = "contestUserInfo", key = "#contestId")
    public List<UserInfo> contestUserInfoCache(Long contestId) {
        List<ContestUser> contestUsers = contestUserMapper.selectList(new LambdaQueryWrapper<ContestUser>()
                .eq(ContestUser::getContestId, contestId)
                .select(ContestUser::getUserId));
        List<Long> groupUserIds = List.of();
        // 用户组校验
        List<Long> groupIds = contestGroupMapper.selectList(new LambdaQueryWrapper<ContestGroup>()
                        .eq(ContestGroup::getContestId, contestId)
                        .select(ContestGroup::getGroupId))
                .stream()
                .map(ContestGroup::getGroupId)
                .toList();
        if (ObjectUtils.isNotEmpty(groupIds)) {
            groupUserIds = groupUserMapper.selectList(new LambdaQueryWrapper<GroupUser>()
                            .in(GroupUser::getGroupId, groupIds)
                            .select(GroupUser::getUserId))
                    .stream()
                    .map(GroupUser::getUserId)
                    .toList();
        }
        if (!contestUsers.isEmpty()) {
            Set<Long> userIds = contestUsers.stream().map(ContestUser::getUserId).collect(Collectors.toSet());
            userIds.addAll(groupUserIds);
            return userInfoMapper.selectList(new LambdaQueryWrapper<UserInfo>()
                    .in(UserInfo::getId, userIds)
                    .select(UserInfo::getId, UserInfo::getUsername, UserInfo::getNickname));
        }
        return List.of();
    }

    @Override
    public List<ContestRecord> contestRecordCache(Long contestId) {
        // Redis 缓存 Key
        String cacheKey = CONTEST_RECORD_CACHE_PREFIX + contestId;
        // 从数据库获取最新提交的 ID 列表
        List<Long> realTimeIds = contestMapper.getRealTimeSubmitIds(contestId);
        if (realTimeIds.isEmpty()) {
            return Collections.emptyList();
        }
        // 获取 Redis 中已有的缓存记录 ID
        Set<Long> cachedIds = redisTemplate.opsForHash().keys(cacheKey)
                .stream()
                .map(o -> Long.parseLong((String) o))
                .collect(Collectors.toSet());
        // 计算未缓存的 ID 列表
        List<Long> uncachedRecordIds = realTimeIds.stream()
                .filter(id -> !cachedIds.contains(id))
                .toList();
        // 查询数据库并存入 Redis（如果有未缓存的数据）
        if (!uncachedRecordIds.isEmpty()) {
            List<ContestRecord> records = contestRecordMapper.selectList(new LambdaQueryWrapper<ContestRecord>()
                    .in(ContestRecord::getId, uncachedRecordIds)
                    .ne(ContestRecord::getStatus, JudgeConstants.PENDING));
            // 转换成 Map<Long, ContestRecord> 存入 Redis，避免 Key 类型问题
            Map<String, ContestRecord> cacheMap = records.stream()
                    .collect(Collectors.toMap(record -> record.getId().toString(), r -> r));
            BoundHashOperations<String, String, ContestRecord> hashOps = redisTemplate.boundHashOps(cacheKey);
            hashOps.putAll(cacheMap);
            hashOps.expire(20, TimeUnit.MINUTES);

        }
        // 返回最终的缓存数据
        ObjectMapper objectMapper = new ObjectMapper();

        return redisTemplate.opsForHash().values(cacheKey)
                .stream()
                .map(obj -> objectMapper.convertValue(obj, ContestRecord.class))
                .sorted(Comparator.comparing(ContestRecord::getSubmitId))
                .toList();

    }

    @Override
    @Cacheable(value = "isContestCreatorOrCollaborator", key = "#contestId+':'+#uid")
    public Boolean isContestCreatorOrCollaborator(Long contestId, Long uid) {
        Contest contest = contestMapper.selectOne(new LambdaQueryWrapper<Contest>()
                .eq(Contest::getId, contestId)
                .select(Contest::getUid,Contest::getId));
        // 合作者
        boolean isCollaborator = contestCollaboratorMapper.exists(new LambdaQueryWrapper<ContestCollaborator>()
                .eq(ContestCollaborator::getContestId, contestId)
                .eq(ContestCollaborator::getUserId, uid));
        // 创建者
        boolean isCreator = contest.getUid().equals(uid);
        return isCollaborator || isCreator;
    }

    @Override
    public void clearContestUserCache(Long contestId, Long uid) {
        redisTemplate.delete("contestUserAccess::" + contestId + ":" + uid);
    }
}
