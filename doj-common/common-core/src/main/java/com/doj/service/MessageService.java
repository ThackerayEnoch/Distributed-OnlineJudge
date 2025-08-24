package com.doj.service;

import com.doj.domain.MailMessage;
import com.doj.model.BatchNotification;

import java.util.List;

/**
 * 通用消息通知服务
 * @author ThackerayEnoch
 * @since 2025/8/22 12:37
 **/
public interface MessageService {
    /**
     * 发送交流信件，如聊天
     * @param to 目标用户ID
     * @param subject 主题
     * @param content 内容
     * @return MailMessage 邮件消息对象
     * @exception com.doj.exception.APIException 发送失败或参数异常时抛出
     * @author ThackerayEnoch
     * @since 2025/8/22 12:46
     **/
    MailMessage sendMailMessage(Long to, String subject, String content);
    /**
     * 发送通知信件，如系统通知
     * @param to 目标用户ID
     * @param subject 主题
     * @param content 内容
     * @return MailMessage 邮件消息对象
     * @exception com.doj.exception.APIException 发送失败或参数异常时抛出
     * @author ThackerayEnoch
     * @since 2025/8/22 12:46
     **/
    MailMessage sendNotificationMessage(Long to, String subject, String content);

    void batchSendNotification(List<BatchNotification> messages);
}
