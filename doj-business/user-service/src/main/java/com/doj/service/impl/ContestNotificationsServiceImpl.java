package com.doj.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.doj.domain.ContestNotifications;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.ContestNotificationsMapper;
import com.doj.pojo.dto.CreateContestNoticeDTO;
import com.doj.pojo.vo.ContestNoticeVO;
import com.doj.service.ContestNotificationsService;
import com.doj.util.AuthUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author ThackerayEnoch
 * @since  2025/12/22 20:43
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ContestNotificationsServiceImpl implements ContestNotificationsService {
    private final ContestNotificationsMapper contestNotificationsMapper;
    private final RedisTemplate<String,Object> redisTemplate;
    private final RedissonClient redissonClient;

    @Override
    public List<ContestNoticeVO> getContestNotices(Long contestId) {
        String cacheKey = "contestNotices:" + contestId;
        String lockKey = "lock:contestNotices" + contestId;
        // 尝试从 Redis 获取缓存
        List<ContestNoticeVO> cachedStat = (List<ContestNoticeVO>) redisTemplate.opsForValue().get(cacheKey);
        if (cachedStat != null) {
            return cachedStat;
        }
        // 缓存未命中，获取分布式锁
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待 5 秒，锁 TTL 10 秒
            if (lock.tryLock(5, 10, TimeUnit.SECONDS)) {
                try {
                    // 尝试从 Redis 获取缓存
                    cachedStat = (List<ContestNoticeVO>) redisTemplate.opsForValue().get(cacheKey);
                    if (cachedStat != null) {
                        return cachedStat;
                    }
                    List<ContestNotifications> notifications = contestNotificationsMapper.selectList(new LambdaQueryWrapper<ContestNotifications>()
                            .eq(ContestNotifications::getContestId, contestId));
                    List<ContestNoticeVO> noticeVOs = notifications.stream().map(notice -> ContestNoticeVO.builder()
                            .id(notice.getId())
                            .title(notice.getTitle())
                            .content(notice.getContent())
                            .createTime(notice.getCreateTime())
                            .author(notice.getNickname())
                            .build()).toList();
                    // 将结果缓存到 Redis，设置过期时间为 1 分钟
                    redisTemplate.opsForValue().set(cacheKey, noticeVOs, 1, TimeUnit.MINUTES);
                    return noticeVOs;
                } finally {
                    lock.unlock();
                }
            } else {
                log.error("获取ContestNotices锁失败: contestId={}", contestId);
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取ContestNotices锁失败: contestId=" + contestId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("ContestNotices线程被意外中断: contestId={}", contestId);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "ContestNotices线程被意外中断: contestId=" + contestId);
        }
    }

    @Override
    public String createContestNotice(CreateContestNoticeDTO dto) {
        ContestNotifications contestNotifications = new ContestNotifications();
        contestNotifications.setContestId(dto.getContestId());
        contestNotifications.setTitle(dto.getTitle());
        contestNotifications.setContent(dto.getContent());
        contestNotifications.setCreateTime(new Date());
        contestNotifications.setUserId(AuthUtils.getLoginUserId());
        contestNotifications.setNickname(AuthUtils.getLoginUser().getNickname());
        contestNotificationsMapper.insert(contestNotifications);
        return "创建成功";
    }
}
