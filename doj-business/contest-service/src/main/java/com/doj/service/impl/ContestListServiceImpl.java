package com.doj.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doj.constant.AppConstants;
import com.doj.constant.ContestConstants;
import com.doj.domain.Contest;
import com.doj.domain.ContestUser;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.enums.impl.ContestStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.ContestMapper;
import com.doj.mapper.ContestUserMapper;
import com.doj.pojo.dao.ContestCacheMapperService;
import com.doj.pojo.dto.JoinContestDTO;
import com.doj.pojo.vo.BlockContestInfoVO;
import com.doj.pojo.vo.ContestListVO;
import com.doj.service.ContestListService;
import com.doj.service.manager.ContestRedisCacheManager;
import com.doj.util.AuthUtils;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 作业列表API的实现
 *
 * @author ThackerayEnoch
 * @since 2025/7/26 21:52
 */
@Slf4j
@Service
@Transactional
@AllArgsConstructor
public class ContestListServiceImpl implements ContestListService {
    private final ContestUserMapper contestUserMapper;
    private final ContestMapper contestMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final RedissonClient redissonClient;
    private final ContestCacheMapperService contestCacheMapperService;
    private final ContestRedisCacheManager contestRedisCacheManager;

    @Override
    public List<ContestListVO> getContests(int currentPage, String type, String content) {
        // 类型异常
        if (!"all".equals(type) && !"own".equals(type)) {
            throw new APIException(ContestStatusEnum.TYPE_NOT_SUPPORT);
        }
        // 搜索文本超长
        if (content.length() > AppConstants.getMaxSearchLength()) {
            throw new APIException(CommonStatusEnum.BAD_REQUEST, "请求失败，搜索内容过长");
        }
        // 偏移量非法
        if (currentPage < 0) {
            throw new APIException(CommonStatusEnum.BAD_REQUEST, "偏移量非法");
        }
        Long uid = AuthUtils.getLoginUserId();
        boolean isAdmin = AuthUtils.getLoginUserPerms().contains("contest:view:all");
        List<ContestListVO> staticData = contestCacheMapperService.searchContestListStaticCache(content);
        List<ContestListVO> userSolveData = contestCacheMapperService.searchContestListUserDataCache(type, content, uid, currentPage, isAdmin);
        // 将userSolveData转换为Map，提高查找效率
        Map<Long, Integer> userSolveMap = userSolveData.stream()
                .collect(Collectors.toMap(ContestListVO::getId, ContestListVO::getSolved));
        // 单循环遍历staticData并填充solved数据
        return staticData.stream()
                .filter(contest -> userSolveMap.containsKey(contest.getId()))
                .peek(contest -> contest.setSolved(userSolveMap.get(contest.getId())))
                .collect(Collectors.toList());
    }

    @Override
    public Integer getContestListCount(String type, String content) {
        Long uid = AuthUtils.getLoginUserId();
        String cacheKey = "contestListCount:" + type + ":" + content + ":" + uid;
        String lockKey = "lock:contestListCount:" + type + ":" + content + ":" + uid;
        // 先尝试从Redis缓存中获取
        Integer cachedCount = (Integer) redisTemplate.opsForValue().get(cacheKey);
        if (cachedCount != null) {
            return cachedCount;
        }
        // 使用Redisson分布式锁
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待 1 秒，锁 TTL 10 秒
            if (lock.tryLock(2, 5, TimeUnit.SECONDS)) {
                try {
                    cachedCount = (Integer) redisTemplate.opsForValue().get(cacheKey);
                    if (cachedCount != null) {
                        return cachedCount;
                    }
                    if (!"all".equals(type) && !"own".equals(type)) {
                        throw new APIException(ContestStatusEnum.TYPE_NOT_SUPPORT);
                    }
                    // 搜索文本超长
                    if (content.length() > AppConstants.getMaxSearchLength()) {
                        throw new APIException(CommonStatusEnum.BAD_REQUEST, "请求失败，搜索内容过长");
                    }
                    boolean isAdmin = AuthUtils.getLoginUserPerms().contains("contest:view:all");
                    return contestMapper.getContestListCount(type, uid, content, isAdmin);
                } finally {
                    lock.unlock();
                }
            } else {
                log.error("获取contestListCount锁失败: contestId={}, problemId={}", type, content);
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取contestListCount锁失败: contestId=" + type + ", problemId=" + content);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("获取contestListCount锁时被中断: contestId={}, problemId={}", type, content, e);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取contestListCount锁时被中断: contestId=" + type + ", problemId=" + content);
        }
    }

    @Override
    public String joinContest(JoinContestDTO dto) {
        Long uid = AuthUtils.getLoginUserId();
        Contest contest = contestMapper.selectOne(new LambdaQueryWrapper<Contest>()
                .eq(Contest::getId, dto.getContestId())
                .select(Contest::getAuth, Contest::getPassword, Contest::getEndTime));
        if (ObjectUtils.isEmpty(contest)) {
            throw new APIException(ContestStatusEnum.CONTEST_NOT_EXIST);
        }
        // 时间校验
        if (contest.getEndTime().before(new Date())) {
            throw new APIException(ContestStatusEnum.CONTEST_HAS_ENDED);
        }
        if (Objects.equals(contest.getAuth(), ContestConstants.CONTEST_AUTH_PROTECTED)) {
            if (ObjectUtils.isEmpty(dto.getPassword().trim())) {
                throw new APIException(CommonStatusEnum.BAD_REQUEST, "密码不可为空");
            }
            if (!contest.getPassword().trim().equals(dto.getPassword())) {
                throw new APIException(ContestStatusEnum.PASSWORD_ERROR);
            }
        } else if (Objects.equals(contest.getAuth(), ContestConstants.CONTEST_AUTH_PRIVATE)) {
            throw new APIException(ContestStatusEnum.PRIVATE_CONTEST);
        }
        try {
            ContestUser contestUser = ContestUser.builder()
                    .contestId(dto.getContestId())
                    .userId(uid)
                    .createTime(new Date())
                    .updateTime(new Date())
                    .build();
            contestUserMapper.insert(contestUser);
        } catch (DuplicateKeyException e) {
            throw new APIException(ContestStatusEnum.USER_ALREADY_EXIST);
        }
        // 清除Redis中关于比赛权限校验缓存
        contestCacheMapperService.clearContestAccessCache(dto.getContestId(), uid);
        contestRedisCacheManager.clearContestUserInfo(dto.getContestId());
        return "加入成功";
    }

    @Override
    @Cacheable(value = "blockContestInfo", key = "#id", unless = "#result == null")
    public BlockContestInfoVO getBlockContestInfo(Long id) {
        Contest contest = contestMapper.selectOne(new LambdaQueryWrapper<Contest>()
                .eq(Contest::getId, id)
                .select(Contest::getAuth, Contest::getTitle));
        if (ObjectUtils.isEmpty(contest)) {
            throw new APIException(ContestStatusEnum.CONTEST_NOT_EXIST);
        }
        return BlockContestInfoVO.builder()
                .title(contest.getTitle())
                .auth(contest.getAuth())
                .build();
    }
}
