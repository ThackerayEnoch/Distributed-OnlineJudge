package com.doj.service.impl;

import com.doj.domain.MailMessage;
import com.doj.constant.MessagePriority;
import com.doj.enums.MessageStatus;
import com.doj.enums.MessageType;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.MailMessageMapper;
import com.doj.model.BatchNotification;
import com.doj.service.MessageService;
import com.doj.util.AuthUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author ThackerayEnoch
 * @since 2025/8/22 12:43
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {
    private final MailMessageMapper mailMessageMapper;

    @Override
    @Transactional
    public MailMessage sendMailMessage(Long to, String subject, String content) {
        validateParameters(to, subject, content);
        MailMessage mailMessage = MailMessage.builder()
                .userId(AuthUtils.getLoginUserId())
                .receiver(to)
                .subject(subject)
                .content(content)
                .type(MessageType.EMAIL)
                .priority(MessagePriority.LOW)
                .status(MessageStatus.PENDING)
                .isRead(false)
                .createTime(new Date())
                .updateTime(new Date())
                .build();
        mailMessageMapper.insert(mailMessage);
        return mailMessage;
    }

    @Override
    @Transactional
    public MailMessage sendNotificationMessage(Long to, String subject, String content) {
        validateParameters(to, subject, content);
        MailMessage mailMessage = MailMessage.builder()
                // 0表示由系统发送
                .userId(0L)
                .receiver(to)
                .subject(subject)
                .content(content)
                .type(MessageType.NOTIFICATION)
                .priority(MessagePriority.MEDIUM)
                .status(MessageStatus.PENDING)
                .isRead(false)
                .createTime(new Date())
                .updateTime(new Date())
                .build();
        mailMessageMapper.insert(mailMessage);
        return mailMessage;
    }

    @Override
    public void batchSendNotification(List<BatchNotification> messages) {
        List<MailMessage> mailMessages = new ArrayList<>();
        for(BatchNotification batchNotification : messages) {
            validateParameters(batchNotification.getReceiver(),batchNotification.getSubject(), batchNotification.getContent());
            MailMessage mailMessage = MailMessage.builder()
                // 0表示由系统发送
                .userId(0L)
                .receiver(batchNotification.getReceiver())
                .subject(batchNotification.getSubject())
                .content( batchNotification.getContent())
                .type(MessageType.NOTIFICATION)
                .priority(MessagePriority.HIGH)
                .status(MessageStatus.PENDING)
                .isRead(false)
                .createTime(new Date())
                .updateTime(new Date())
                .build();
            mailMessages.add(mailMessage);
        }
        mailMessageMapper.batchInsert(mailMessages);
    }

    private void validateParameters(Long to, String subject, String content) {
        if (to == null || subject == null || content == null) {
            throw new APIException(CommonStatusEnum.BAD_REQUEST, "发送通知参数不能为空");
        }
        if (subject.isEmpty() || content.isEmpty()) {
            throw new IllegalArgumentException("主题和内容不能为空");
        }
        if (subject.length() > 255) {
            throw new APIException(CommonStatusEnum.BAD_REQUEST, "主题长度不能超过255个字符");
        }
        if (content.length() > 65535) {
            throw new APIException(CommonStatusEnum.BAD_REQUEST, "内容长度不能超过65535个字符");
        }
        if (to <= 0) {
            throw new APIException(CommonStatusEnum.BAD_REQUEST, "目标用户ID无效");
        }
    }
}
