package com.doj.pojo.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.doj.constant.JudgeConstants;
import com.doj.domain.*;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.pojo.vo.ContestProblemsVO;
import com.doj.util.AuthUtils;
import com.fasterxml.jackson.core.type.TypeReference;
import com.doj.exception.APIException;
import com.doj.mapper.*;
import com.doj.pojo.dao.ContestCacheMapperService;
import com.doj.pojo.vo.ContestListVO;
import com.doj.pojo.vo.ContestSummaryVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.BoundHashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static org.jsoup.select.Selector.select;

/**
 * @author ThackerayEnoch
 * @since 2025/3/8 21:59
 */
@Slf4j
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
    private final RedisTemplate<String, Object> redisTemplate;
    private final RedissonClient redissonClient;
    private final CacheManager cacheManager;

    private static final String CONTEST_RECORD_CACHE_PREFIX = "contest:records:";
    private final ContestGroupMapper contestGroupMapper;
    private final ContestCollaboratorMapper contestCollaboratorMapper;


    @Override
    @Cacheable(value = "contestInfo", key = "#contestId")
    public ContestSummaryVO contestStaticInfoCache(Long contestId) {
        String lockKey = "lock:contestInfo:" + contestId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            if (lock.tryLock(5, 10, TimeUnit.SECONDS)) {
                try {
                    //获取缓存
                    Cache cache = cacheManager.getCache("contestInfo");
                    Cache.ValueWrapper wrapper = null;
                    if (cache != null) {
                        wrapper = cache.get(contestId);
                    }
                    if (wrapper != null) return (ContestSummaryVO) wrapper.get();

                    return contestMapper.getHomeworkSummary(contestId);
                } finally {
                    lock.unlock();
                }
            } else {
                log.error("获取contestInfo锁失败: contestId={}", contestId);
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取contestInfo锁失败: contestId=" + contestId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("contestInfo线程被意外中断: contestId={}", contestId);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "contestInfo线程被意外中断: contestId=" + contestId);
        }
    }

    @Override
    @Cacheable(value = "contestProblem", key = "#contestId")
    public List<ContestProblem> contestProblemCache(Long contestId) {
        String lockKey = "lock:contestProblem:" + contestId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            if (lock.tryLock(5, 10, TimeUnit.SECONDS)) {
                try {
                    //获取缓存
                    Cache cache = cacheManager.getCache("contestProblem");
                    Cache.ValueWrapper wrapper = null;
                    if (cache != null) {
                        wrapper = cache.get(contestId);
                    }
                    if (wrapper != null) return (List<ContestProblem>) wrapper.get();

                    return contestProblemMapper.selectList(new LambdaQueryWrapper<ContestProblem>()
                            .eq(ContestProblem::getContestId, contestId)
                            .select(ContestProblem::getProblemId, ContestProblem::getDisplayId));
                } finally {
                    lock.unlock();
                }
            } else {
                log.error("获取contestProblem锁失败: contestId={}", contestId);
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取contestProblem锁失败: contestId=" + contestId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("contestProblem线程被意外中断: contestId={}", contestId);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "contestProblem线程被意外中断: contestId=" + contestId);
        }
    }

    @Override
    @Cacheable(value = "contestUserInfo", key = "#contestId")
    public List<UserInfo> contestUserInfoCache(Long contestId) {
        String lockKey = "lock:contestUserInfo:" + contestId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            if (lock.tryLock(5, 10, TimeUnit.SECONDS)) {
                try {
                    //获取缓存
                    Cache cache = cacheManager.getCache("contestUserInfo");
                    Cache.ValueWrapper wrapper = null;
                    if (cache != null) {
                        wrapper = cache.get(contestId);
                    }
                    if (wrapper != null) return (List<UserInfo>) wrapper.get();
                    // 最终用户id
                    Set<Long> userIds = new HashSet<>();
                    Contest contest = contestMapper.selectOne(new LambdaQueryWrapper<Contest>()
                            .eq(Contest::getId, contestId)
                            .select(Contest::getIsHideAdminUser, Contest::getUid));
                    if (!contest.getIsHideAdminUser()) {
                        userIds.add(contest.getUid());
                        List<ContestCollaborator> contestCollaborators = contestCollaboratorMapper.selectList(new LambdaQueryWrapper<ContestCollaborator>()
                                .eq(ContestCollaborator::getContestId, contestId)
                                .select(ContestCollaborator::getUserId));
                        if (!contestCollaborators.isEmpty()) {
                            Set<Long> result = contestCollaborators.stream().map(ContestCollaborator::getUserId).collect(Collectors.toSet());
                            if (ObjectUtils.isNotEmpty(result)) {
                                userIds.addAll(result);
                            }
                        }
                    }
                    List<ContestUser> contestUsers = contestUserMapper.selectList(new LambdaQueryWrapper<ContestUser>()
                            .eq(ContestUser::getContestId, contestId)
                            .select(ContestUser::getUserId));
                    if (!contestUsers.isEmpty()) {
                        Set<Long> result = contestUsers.stream().map(ContestUser::getUserId).collect(Collectors.toSet());
                        if (ObjectUtils.isNotEmpty(result)) {
                            userIds.addAll(result);
                        }
                    }
                    // 用户组校验
                    List<Long> groupIds = contestGroupMapper.selectList(new LambdaQueryWrapper<ContestGroup>()
                                    .eq(ContestGroup::getContestId, contestId)
                                    .select(ContestGroup::getGroupId))
                            .stream()
                            .map(ContestGroup::getGroupId)
                            .toList();
                    if (ObjectUtils.isNotEmpty(groupIds)) {
                        Set<Long> result = groupUserMapper.selectList(new LambdaQueryWrapper<GroupUser>()
                                        .in(GroupUser::getGroupId, groupIds)
                                        .select(GroupUser::getUserId))
                                .stream()
                                .map(GroupUser::getUserId)
                                .collect(Collectors.toSet());
                        if (ObjectUtils.isNotEmpty(result)) {
                            userIds.addAll(result);
                        }
                    }
                    // 非空检查
                    if (!userIds.isEmpty()) {
                        return userInfoMapper.selectList(new LambdaQueryWrapper<UserInfo>()
                                .in(UserInfo::getId, userIds)
                                .select(UserInfo::getId, UserInfo::getUsername, UserInfo::getNickname));
                    }
                    return Collections.emptyList();
                } finally {
                    lock.unlock();
                }
            } else {
                log.error("获取contestUserInfo锁失败: contestId={}", contestId);
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取contestUserInfo锁失败: contestId=" + contestId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("contestUserInfo线程被意外中断: contestId={}", contestId);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "contestUserInfo线程被意外中断: contestId=" + contestId);
        }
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
                    .ne(ContestRecord::getStatus, JudgeConstants.PENDING)
                    .select(ContestRecord::getId, ContestRecord::getStatus, ContestRecord::getTime,
                            ContestRecord::getProblemId, ContestRecord::getUserId, ContestRecord::getSubmitId));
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
    public void clearContestAccessCache(Long contestId, Long uid) {
        redisTemplate.delete("contestAccessPerm::" + contestId + ":" + uid);
    }

    @Override
    @Cacheable(value = "searchContestListStatic", key = "#searchContent")
    public List<ContestListVO> searchContestListStaticCache(String searchContent) {
        String lockKey = String.format("lock:searchContestListStaticCache:%s", searchContent);
        // 使用 Redisson 分布式锁
        RLock lock = redissonClient.getLock(lockKey);
        try {
            if (lock.tryLock(5, 10, TimeUnit.SECONDS)) {
                try {
                    //获取缓存
                    Cache cache = cacheManager.getCache("searchContestListStatic");
                    Cache.ValueWrapper wrapper = null;
                    if (cache != null) {
                        wrapper = cache.get(searchContent);
                    }
                    if (wrapper != null) return (List<ContestListVO>) wrapper.get();
                    return contestMapper.searchContestListStatic(searchContent);
                } finally {
                    lock.unlock();
                }
            } else {
                log.error("获取searchContestListStatic锁失败: content={}", searchContent);
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取searchContestListStatic锁失败: content=" + searchContent);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("searchContestListStatic线程被意外中断: content={}", searchContent);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "searchContestListStatic线程被意外中断: content=" + searchContent);
        }
    }

    @Override
    public List<ContestListVO> searchContestListUserDataCache(String type, String searchContent, Long uid, Integer page, boolean isAdmin) {
        String cacheKey = String.format("searchContestListUserData:%s:%d:%s:%d", type, page, searchContent, uid);
        String lockKey = String.format("lock:searchContestListUserData:%s:%d:%s:%d", type, page, searchContent, uid);
        Object cachedObj = redisTemplate.opsForValue().get(cacheKey);
        if (cachedObj != null) {
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.convertValue(cachedObj,
                    new TypeReference<>() {
                    });
        }
        // 使用 Redisson 分布式锁
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待 1 秒，锁 TTL 10 秒
            if (lock.tryLock(2, 5, TimeUnit.SECONDS)) {
                try {
                    // 再次获取缓存
                    cachedObj = redisTemplate.opsForValue().get(cacheKey);
                    if (cachedObj != null) {
                        ObjectMapper objectMapper = new ObjectMapper();
                        return objectMapper.convertValue(cachedObj,
                                new TypeReference<>() {
                                });
                    }
                    // 无缓存
                    List<ContestListVO> contestList = contestMapper.searchContestListUserData(type, searchContent, uid, page, isAdmin);
                    // 设置缓存，过期时间 2 分钟
                    if (!contestList.isEmpty()) {
                        redisTemplate.opsForValue().set(cacheKey, contestList, 2, TimeUnit.MINUTES);
                        return contestList;
                    }
                    return List.of();
                } finally {
                    lock.unlock();
                }
            } else {
                log.error("获取searchContestListUserData锁失败: {}", searchContent);
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取searchContestListUserData锁失败" + searchContent);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("searchContestListUserData线程被意外中断: {}", searchContent);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "searchContestListUserData线程被意外中断" + searchContent);
        }
    }

    @Override
    @Cacheable(value = "contestProblemsStatic", key = "#contestId")
    public List<ContestProblemsVO> getContestProblemsStatic(Long contestId) {
        String lockKey = "lock:contestProblemsStatic:" + contestId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            if (lock.tryLock(2, 5, TimeUnit.SECONDS)) {
                try {
                    //获取缓存
                    Cache cache = cacheManager.getCache("contestProblemsStatic");
                    Cache.ValueWrapper wrapper = null;
                    if (cache != null) {
                        wrapper = cache.get(contestId);
                    }
                    if (wrapper != null) return (List<ContestProblemsVO>) wrapper.get();

                    return contestProblemMapper.selectContestProblems(contestId);
                } finally {
                    lock.unlock();
                }
            } else {
                log.error("获取contestProblemsStatic锁失败: contestId={}", contestId);
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取contestProblemsStatic锁失败: contestId=" + contestId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("contestProblemsStatic线程被意外中断: contestId={}", contestId);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "contestProblemsStatic线程被意外中断: contestId=" + contestId);
        }
    }

    @Override
    public List<ContestProblemsVO> getContestProblemStat(Long contestId) {
        String cacheKey = "contestProblemSolvedStat:" + contestId;
        String lockKey = "lock:contestProblemSolvedStat:" + contestId;
        Object cachedObj = redisTemplate.opsForValue().get(cacheKey);
        if (cachedObj != null) {
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.convertValue(cachedObj, new TypeReference<>() {
            });
        }

        // 使用 Redisson 分布式锁
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待 5 秒，锁 TTL 10 秒
            if (lock.tryLock(5, 10, TimeUnit.SECONDS)) {
                try {
                    // 再次获取缓存
                    cachedObj = redisTemplate.opsForValue().get(cacheKey);
                    if (cachedObj != null) {
                        ObjectMapper objectMapper = new ObjectMapper();
                        return objectMapper.convertValue(cachedObj, new TypeReference<>() {
                        });
                    }
                    // 无缓存
                    List<ContestProblemsVO> problemStatList = contestProblemMapper.getProblemStat(contestId);
                    // 设置缓存，过期时间 2 分钟
                    if (!problemStatList.isEmpty()) {
                        redisTemplate.opsForValue().set(cacheKey, problemStatList, 10, TimeUnit.SECONDS);
                        return problemStatList;
                    }
                    return List.of();
                } finally {
                    lock.unlock();
                }
            } else {
                log.error("获取contestProblemStat锁失败: contestId={}", contestId);
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取contestProblemStat锁失败: contestId=" + contestId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("contestProblemStat线程被意外中断: contestId={}", contestId);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "contestProblemStat线程被意外中断: contestId=" + contestId);
        }
    }

    @Override
    public Set<Long> getContestCreatorOrCollaboratorCache(Long contestId) {
        Long creator = contestMapper.selectOne(new LambdaQueryWrapper<Contest>()
                .eq(Contest::getId, contestId)
                .select(Contest::getUid)
        ).getUid();
        Set<Long> collaborators = contestMapper.getContestCollaborators(contestId);
        Set<Long> result = new HashSet<>();
        result.add(creator);
        if (ObjectUtils.isNotEmpty(collaborators)) {
            result.addAll(collaborators);
        }
        return result;
    }
}
