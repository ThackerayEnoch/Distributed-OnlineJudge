package com.doj.service.impl;

import cn.hutool.extra.mail.Mail;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.doj.constant.MessagePriority;
import com.doj.controller.MailMessageController;
import com.doj.domain.MailMessage;
import com.doj.enums.MessageStatus;
import com.doj.enums.MessageType;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.CommentsMapper;
import com.doj.mapper.MailMessageMapper;
import com.doj.pojo.bo.MailBO;
import com.doj.pojo.dto.SendMailDTO;
import com.doj.pojo.vo.MailDetailVO;
import com.doj.pojo.vo.MailVO;
import com.doj.pojo.vo.NotificationVO;
import com.doj.pojo.vo.SimpleMessageVO;
import com.doj.service.MessageService;
import com.doj.service.UserMessageService;
import com.doj.util.AuthUtils;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/22 20:19
 */
@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class UserMessageServiceImpl implements UserMessageService {

    private final CommentsMapper commentsMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final RedissonClient redissonClient;
    private final MailMessageMapper mailMessageMapper;
    private final String UNREAD_NOTIFICATIONS_CACHE_KEY_PREFIX = "unreadNotifications:";
    private final MessageService messageService;

    @Override
    public List<SimpleMessageVO> loadUnreadNotifications() {
        String cacheKey = UNREAD_NOTIFICATIONS_CACHE_KEY_PREFIX + AuthUtils.getLoginUserId();
        String lockKey = "lock:unreadNotifications:" + AuthUtils.getLoginUserId();
        Object cachedObj = redisTemplate.opsForValue().get(cacheKey);
        if (cachedObj != null) {
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.convertValue(cachedObj,
                    new TypeReference<>() {
                    });
        }
        // 缓存未命中，获取分布式锁
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待 2 秒，锁 TTL 5 秒
            if (lock.tryLock(2, 5, TimeUnit.SECONDS)) {
                try {
                    // 再次检查缓存（双检锁）
                    cachedObj = redisTemplate.opsForValue().get(cacheKey);
                    if (cachedObj != null) {
                        ObjectMapper objectMapper = new ObjectMapper();
                        return objectMapper.convertValue(cachedObj,
                                new TypeReference<>() {
                                });
                    }
                    Long userId = AuthUtils.getLoginUserId();
                    List<SimpleMessageVO> unreadNotification = commentsMapper.loadUnreadNotifications(userId);
                    List<Long> ids = unreadNotification.stream()
                            .map(SimpleMessageVO::getId)
                            .toList();
                    if (!ids.isEmpty()) {
                        mailMessageMapper.update(new LambdaUpdateWrapper<MailMessage>()
                                .in(MailMessage::getId, ids)
                                .set(MailMessage::getStatus, MessageStatus.SENT));
                    }
                    // 写入缓存，设置 60 秒 TTL
                    redisTemplate.opsForValue().set(cacheKey, unreadNotification, 60, TimeUnit.SECONDS);
                    return unreadNotification;
                } finally {
                    lock.unlock();
                }
            } else {
                log.warn("获取未读消息锁失败，可能有其他线程正在处理: userId={}", AuthUtils.getLoginUserId());
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取未读消息锁失败，可能有其他线程正在处理");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("获取未读消息锁时被中断: userId={}", AuthUtils.getLoginUserId(), e);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取未读消息锁时被中断");
        }
    }

    @Override
    public List<NotificationVO> loadAllNotifications(Integer offset, Integer read, String searchContent) {
        List<NotificationVO> vos = commentsMapper.loadAllNotifications(AuthUtils.getLoginUserId(), offset, read, searchContent);
        return updateMessageStatus(vos);
    }

    @Override
    public String markNotificationsAsRead(List<Long> notificationIds) {
        Set<Long> userIds = mailMessageMapper.selectList(new LambdaQueryWrapper<MailMessage>()
                        .in(MailMessage::getId, notificationIds)
                        .select(MailMessage::getReceiver))
                .stream()
                .map(MailMessage::getReceiver)
                .collect(Collectors.toSet());
        if (userIds.isEmpty()) {
            throw new APIException(CommonStatusEnum.BAD_REQUEST, "通知不存在");
        }
        if (userIds.size() > 1 || !userIds.contains(AuthUtils.getLoginUserId())) {
            throw new APIException(CommonStatusEnum.BAD_REQUEST, "只能标记自己的通知为已读");
        }
        mailMessageMapper.update(new LambdaUpdateWrapper<MailMessage>()
                .in(MailMessage::getId, notificationIds)
                .set(MailMessage::getIsRead, 1));
        redisTemplate.delete(UNREAD_NOTIFICATIONS_CACHE_KEY_PREFIX + AuthUtils.getLoginUserId());
        return "标记已读成功";
    }


    @Override
    public Integer getNotificationsCount(Integer read, String searchContent) {
        return commentsMapper.getNotificationsCount(AuthUtils.getLoginUserId(), read, searchContent);
    }


    @Override
    public String deleteNotifications(List<Long> ids) {
        Long uid = AuthUtils.getLoginUserId();
        mailMessageMapper.delete(new LambdaQueryWrapper<MailMessage>()
                .in(MailMessage::getId, ids)
                .eq(MailMessage::getReceiver, uid));
        return "删除成功";
    }

    @Override
    public List<MailVO> loadAllMails(Integer offset, Integer read, String searchContent) {
        Long uid = AuthUtils.getLoginUserId();
        List<MailVO> mailVOS = commentsMapper.loadAllMails(uid, offset, read, searchContent);
        List<Long> ids = new ArrayList<>(mailVOS.stream().map(MailVO::getId).toList());
        if (ObjectUtils.isNotEmpty(ids)) {
            List<Long> childIds = mailMessageMapper.selectList(new LambdaQueryWrapper<MailMessage>()
                    .in(MailMessage::getParentId, ids)
                    .select(MailMessage::getId)).stream().map(MailMessage::getId).toList();
            ids.addAll(childIds);
        }
        if (!ids.isEmpty()) {
            mailMessageMapper.update(new LambdaUpdateWrapper<MailMessage>()
                    .in(MailMessage::getId, ids)
                    .eq(MailMessage::getReceiver, uid)
                    .set(MailMessage::getStatus, MessageStatus.SENT));
        }
        return mailVOS;
    }

    @Override
    public Integer loadAllMailsCount(Integer read, String searchContent) {
        return commentsMapper.loadAllMailsCount(AuthUtils.getLoginUserId(), read, searchContent);
    }

    @Override
    public MailDetailVO loadMailDetail(Long id) {
        Long uid = AuthUtils.getLoginUserId();
        MailBO parent = commentsMapper.getParent(id);
        if (parent == null) {
            throw new APIException(CommonStatusEnum.BAD_REQUEST, "消息不存在");
        }
        if (!uid.equals(parent.getUserId()) && !uid.equals(parent.getReceiver())) {
            throw new APIException(CommonStatusEnum.BAD_REQUEST, "您无权访问该会话");
        }
        if (parent.getType() == MessageType.NOTIFICATION) {
            int count = mailMessageMapper.update(new LambdaUpdateWrapper<MailMessage>()
                    .eq(MailMessage::getId, id)
                    .eq(MailMessage::getReceiver, AuthUtils.getLoginUserId())
                    .set(MailMessage::getIsRead, true));
            if (count > 0) {
                parent.setIsRead(true);
            }
            return MailDetailVO.builder()
                    .isNotification(true)
                    .parentMail(parent)
                    .build();
        }
        // 查询子消息
        List<MailBO> childMail = commentsMapper.getChildMail(id);
        List<Long> confirmIds = new ArrayList<>(childMail.stream().map(MailBO::getId).toList());
        confirmIds.add(parent.getId());
        mailMessageMapper.update(new LambdaUpdateWrapper<MailMessage>()
                .in(MailMessage::getId, confirmIds)
                .eq(MailMessage::getReceiver, AuthUtils.getLoginUserId())
                .set(MailMessage::getIsRead, true)
                .set(MailMessage::getStatus, MessageStatus.SENT));
        if (parent.getReceiver().equals(uid)) {
            parent.setIsRead(true);
            parent.setIsSent(true);
        }
        for (MailBO mailBO : childMail) {
            if (mailBO.getReceiver().equals(uid)) {
                mailBO.setIsRead(true);
                mailBO.setIsSent(true);
            }
        }
        return MailDetailVO.builder()
                .isNotification(false)
                .parentMail(parent)
                .childMails(childMail)
                .build();
    }

    @Override
    public Long sendMail(SendMailDTO dto) {
        Long uid = AuthUtils.getLoginUserId();
        if (dto.getParentId() != null) {
            MailMessage message = mailMessageMapper.selectOne(new LambdaQueryWrapper<MailMessage>()
                    .eq(MailMessage::getId, dto.getParentId())
                    .select(MailMessage::getReceiver, MailMessage::getUserId, MailMessage::getSubject));
            if (message == null) {
                throw new APIException(CommonStatusEnum.BAD_REQUEST, "不存在的父级消息");
            }
            if (!uid.equals(message.getReceiver()) && !uid.equals(message.getUserId())) {
                throw new APIException(CommonStatusEnum.BAD_REQUEST, "无权参与此聊天");
            }
            String subject = "您的会话" + message.getSubject() + "有了新的回复";
            String content = AuthUtils.getLoginUser().getNickname() + "回复了您的问题：\n" + dto.getContent();
            messageService.sendNotificationMessage(dto.getReceiver(), subject, content);
            redisTemplate.delete("unreadNotifications:" + dto.getReceiver());
        }
        if (Objects.equals(dto.getReceiver(), uid)) {
            throw new APIException(CommonStatusEnum.BAD_REQUEST, "不能给自己发送消息");
        }
        MailMessage message = MailMessage.builder()
                .userId(uid)
                .receiver(dto.getReceiver())
                .parentId(dto.getParentId())
                .content(dto.getContent())
                .subject(dto.getSubject())
                .type(MessageType.EMAIL)
                .status(MessageStatus.PENDING)
                .priority(MessagePriority.LOW)
                .isRead(false)
                .createTime(new Date())
                .updateTime(new Date())
                .build();
        mailMessageMapper.insert(message);
        return message.getId();
    }


    private List<NotificationVO> updateMessageStatus(List<NotificationVO> allMails) {
        List<Long> ids = allMails.stream()
                .map(NotificationVO::getId)
                .toList();
        if (!ids.isEmpty()) {
            mailMessageMapper.update(new LambdaUpdateWrapper<MailMessage>()
                    .in(MailMessage::getId, ids)
                    .set(MailMessage::getStatus, MessageStatus.SENT));
        }
        return allMails;
    }
}
