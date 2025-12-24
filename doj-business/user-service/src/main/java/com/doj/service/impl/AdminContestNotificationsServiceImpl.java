package com.doj.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.doj.constant.PermConstans;
import com.doj.domain.ContestClarification;
import com.doj.domain.ContestNotifications;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.ContestClarificationMapper;
import com.doj.mapper.ContestNotificationsMapper;
import com.doj.pojo.dto.CreateContestNoticeDTO;
import com.doj.pojo.dto.ReplyConversationDTO;
import com.doj.pojo.vo.AdminConversationVO;
import com.doj.pojo.vo.ContestNoticeVO;
import com.doj.pojo.vo.ConversationMessageVO;
import com.doj.pojo.vo.QueryNoticeAndConversationVO;
import com.doj.service.AdminContestNotificationsService;
import com.doj.util.AuthUtils;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author ThackerayEnoch
 * @since 2025/12/22 20:43
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
@RequiredArgsConstructor
public class AdminContestNotificationsServiceImpl implements AdminContestNotificationsService {
    private final ContestNotificationsMapper contestNotificationsMapper;
    private final ContestClarificationMapper contestClarificationMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final RedissonClient redissonClient;
    private final CacheManager cacheManager;

    @Override
    public List<ContestNoticeVO> getContestNotices(Long contestId) {
        String lockKey = "lock:contestNotices:" + contestId;

        // 1. 手动从缓存取
        Cache cache = cacheManager.getCache("contestNotices");
        Cache.ValueWrapper wrapper = null;
        if (cache != null) {
            wrapper = cache.get(contestId);
        }
        if (wrapper != null) {
            //noinspection unchecked
            return (List<ContestNoticeVO>) wrapper.get();
        }

        // 2. 加分布式锁
        RLock lock = redissonClient.getLock(lockKey);
        try {
            if (lock.tryLock(5, 10, TimeUnit.SECONDS)) {
                try {
                    // 3. 二次检查缓存
                    if (cache != null) {
                        wrapper = cache.get(contestId);
                    }
                    if (wrapper != null) {
                        //noinspection unchecked
                        return (List<ContestNoticeVO>) wrapper.get();
                    }

                    // 4. 查库并手动存入缓存
                    List<ContestNotifications> notifications = contestNotificationsMapper.selectList(new LambdaQueryWrapper<ContestNotifications>()
                            .eq(ContestNotifications::getContestId, contestId));
                    List<ContestNoticeVO> noticeVOs = notifications.stream().map(notice -> ContestNoticeVO.builder()
                            .id(notice.getId())
                            .title(notice.getTitle())
                            .content(notice.getContent())
                            .createTime(notice.getCreateTime())
                            .author(notice.getNickname())
                            .build()).toList();

                    if (cache != null) {
                        cache.put(contestId, noticeVOs);
                    }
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
        // 清除缓存，确保下一次读取能看到新创建的公告
        Cache cache = cacheManager.getCache("contestNotices");
        if (cache != null) {
            cache.evict(dto.getContestId());
        }
        return "创建成功";
    }

    @Override
    public List<AdminConversationVO> getAdminConversations(Long contestId) {
        // 1. 一次性获取所有数据并按时间排序（方便后续直接获取最后一条回复）
        List<ContestClarification> allClarifications = contestClarificationMapper.selectList(
                new LambdaQueryWrapper<ContestClarification>()
                        .eq(ContestClarification::getContestId, contestId)
                        .orderByAsc(ContestClarification::getCreateTime));

        if (allClarifications.isEmpty()) {
            return Collections.emptyList();
        }

        // 2. 将数据按 parentId 分组：Map<ParentId, List<SubMessages>>
        // 注意：主问题的 parentId 为 null，在 Map 中通常以 null 为 key
        Map<Long, List<ContestClarification>> replyMap = allClarifications.stream()
                .filter(c -> c.getParentId() != null)
                .collect(Collectors.groupingBy(ContestClarification::getParentId));

        // 3. 提取主问题并组装 VO
        return allClarifications.stream()
                .filter(c -> c.getParentId() == null)
                .map(mainQuestion -> {
                    List<ContestClarification> replies = replyMap.getOrDefault(mainQuestion.getId(), Collections.emptyList());

                    // 计算未读数 (来自用户且未读)
                    long unreadCount = replies.stream()
                            .filter(r -> !r.getIsFromAdmin() && !r.getIsRead())
                            .count();

                    // 获取最后一条回复（因为之前按时间升序排过，直接取最后一个即可）
                    // 如果没有回复，则最后一条消息是主问题本身
                    ContestClarification lastMsg = replies.isEmpty() ? mainQuestion : replies.get(replies.size() - 1);

                    return AdminConversationVO.builder()
                            .id(mainQuestion.getId())
                            .userId(mainQuestion.getUserId())
                            .userNickname(mainQuestion.getNickname())
                            .unreadCount((int) unreadCount)
                            .lastMessageContent(lastMsg.getContent())
                            .lastTime(lastMsg.getCreateTime().toString())
                            .build();
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<ConversationMessageVO> getConversationMessages(Long contestId, Long conversationId) {
        List<ContestClarification> allClarifications = new ArrayList<>();
        ContestClarification mainClarification = contestClarificationMapper.selectOne(
                new LambdaQueryWrapper<ContestClarification>()
                        .eq(ContestClarification::getContestId, contestId)
                        .eq(ContestClarification::getId, conversationId)
                        .isNull(ContestClarification::getParentId)
        );
        if (mainClarification == null) {
            return Collections.emptyList();
        }
        allClarifications.add(mainClarification);
        List<ContestClarification> comments = contestClarificationMapper.selectList(
                new LambdaQueryWrapper<ContestClarification>()
                        .eq(ContestClarification::getContestId, contestId)
                        .eq(ContestClarification::getParentId, conversationId)
                        .orderByAsc(ContestClarification::getCreateTime));
        allClarifications.addAll(comments);
        List<Long> idsToUpdate = allClarifications.stream()
                .filter(c -> !c.getIsFromAdmin() && !c.getIsRead())
                .map(ContestClarification::getId)
                .toList();
        if (!idsToUpdate.isEmpty()) {
            contestClarificationMapper.update(new LambdaUpdateWrapper<ContestClarification>()
                    .in(ContestClarification::getId, idsToUpdate)
                    .set(ContestClarification::getIsRead, true));
        }
        return allClarifications.stream().map(clarification -> ConversationMessageVO.builder()
                .id(clarification.getId())
                .content(clarification.getContent())
                .isFromAdmin(clarification.getIsFromAdmin())
                .nickname(clarification.getNickname())
                .createTime(clarification.getCreateTime().toString())
                .build()).toList();
    }

    @Override
    public Long adminReplyConversation(ReplyConversationDTO dto) {
        ContestClarification reply = ContestClarification.builder()
                .contestId(dto.getContestId())
                .parentId(dto.getConversationId())
                .content(dto.getContent())
                .isFromAdmin(true)
                .isRead(false)
                .createTime(new Date())
                .userId(AuthUtils.getLoginUserId())
                .nickname(AuthUtils.getLoginUser().getNickname())
                .build();
        int result = contestClarificationMapper.insert(reply);
        if (result == 1) {
            return reply.getId();
        }
        return 0L;
    }

    @Override
    public QueryNoticeAndConversationVO queryNoticeAndConversation(Long contestId) {
        Long roleId = AuthUtils.getLoginUser().getRoleId();
        boolean isAdmin = roleId != null && roleId <= PermConstans.ROLE_COLLABORATOR;
        Long userId = AuthUtils.getLoginUserId();

        String cacheKey = "queryNoticeAndConversation:" + contestId + ":" + userId + ":" + (isAdmin ? "1" : "0");
        String lockKey = "lock:queryNoticeAndConversation:" + contestId + ":" + userId + ":" + (isAdmin ? "1" : "0");

        // 1. 尝试从 Redis 取缓存
        QueryNoticeAndConversationVO cached = (QueryNoticeAndConversationVO) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }

        // 2. 缓存未命中，获取分布式锁
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待 2 秒，锁 TTL 5 秒
            if (lock.tryLock(2, 5, TimeUnit.SECONDS)) {
                try {
                    // 双检缓存
                    cached = (QueryNoticeAndConversationVO) redisTemplate.opsForValue().get(cacheKey);
                    if (cached != null) {
                        return cached;
                    }

                    boolean existUnreadMessage = false;
                    // 获取所有公告ID（最多 20 条）
                    List<ContestNotifications> notifications = contestNotificationsMapper.selectList(new LambdaQueryWrapper<ContestNotifications>()
                            .eq(ContestNotifications::getContestId, contestId)
                            .select(ContestNotifications::getId)
                            .last("LIMIT 20"));
                    List<Long> noticeIds = notifications.stream().map(ContestNotifications::getId).toList();

                    if (!isAdmin) {
                        // 查询主会话
                        ContestClarification clarification = contestClarificationMapper.selectOne(new LambdaQueryWrapper<ContestClarification>()
                                .eq(ContestClarification::getContestId, contestId)
                                .eq(ContestClarification::getUserId, userId)
                                .isNull(ContestClarification::getParentId)
                                .select(ContestClarification::getId));
                        if (clarification != null) {
                            // 主会话不为空，查询是否存在未读的管理员回复
                            existUnreadMessage = contestClarificationMapper.selectCount(new LambdaQueryWrapper<ContestClarification>()
                                    .eq(ContestClarification::getContestId, contestId)
                                    .eq(ContestClarification::getParentId, clarification.getId())
                                    .eq(ContestClarification::getIsRead, false)
                                    .eq(ContestClarification::getIsFromAdmin, true)) > 0;
                        }
                    } else {
                        // 管理员查询是否存在未读的用户消息
                        existUnreadMessage = contestClarificationMapper.selectCount(new LambdaQueryWrapper<ContestClarification>()
                                .eq(ContestClarification::getContestId, contestId)
                                .eq(ContestClarification::getIsRead, false)
                                .eq(ContestClarification::getIsFromAdmin, false)) > 0;
                    }

                    cached = QueryNoticeAndConversationVO.builder()
                            .notifications(noticeIds)
                            .existUnreadMessage(existUnreadMessage)
                            .build();

                    // 写入缓存，TTL 60 秒
                    // 仅在不是(管理员且存在未读消息)时写缓存
                    if (!isAdmin || !existUnreadMessage) {
                        redisTemplate.opsForValue().set(cacheKey, cached, 60, TimeUnit.SECONDS);
                    }

                    return cached;
                } finally {
                    lock.unlock();
                }
            } else {
                log.error("获取QueryNoticeAndConversation锁失败: contestId={}, userId={}, isAdmin={}", contestId, userId, isAdmin);
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取QueryNoticeAndConversation锁失败: contestId=" + contestId + ", userId=" + userId + ", isAdmin=" + isAdmin);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("QueryNoticeAndConversation线程被意外中断: contestId={}, userId={}, isAdmin={}", contestId, userId, isAdmin);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "QueryNoticeAndConversation线程被意外中断: contestId=" + contestId + ", userId=" + userId + ", isAdmin=" + isAdmin);
        }
    }
}
