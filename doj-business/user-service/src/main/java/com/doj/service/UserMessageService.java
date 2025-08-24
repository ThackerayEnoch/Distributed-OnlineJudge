package com.doj.service;

import com.doj.pojo.dto.SendMailDTO;
import com.doj.pojo.vo.MailDetailVO;
import com.doj.pojo.vo.MailVO;
import com.doj.pojo.vo.NotificationVO;
import com.doj.pojo.vo.SimpleMessageVO;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public interface UserMessageService {
    List<SimpleMessageVO> loadUnreadNotifications();
    List<NotificationVO> loadAllNotifications(Integer offset, Integer read, String searchContent);
    String markNotificationsAsRead(List<Long> notificationIds);
    Integer getNotificationsCount(Integer read, String searchContent);
    String deleteNotifications(List<Long> ids);


    List<MailVO> loadAllMails(Integer offset, Integer read, String searchContent);

    Integer loadAllMailsCount(Integer read, String searchContent);

    MailDetailVO loadMailDetail(Long id);

    Long sendMail(SendMailDTO dto);
}
