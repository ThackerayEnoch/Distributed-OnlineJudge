package com.doj.controller;

import com.doj.pojo.dto.SendMailDTO;
import com.doj.pojo.vo.MailDetailVO;
import com.doj.pojo.vo.MailVO;
import com.doj.pojo.vo.NotificationVO;
import com.doj.pojo.vo.SimpleMessageVO;
import com.doj.service.UserMessageService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/22 13:08
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class MailMessageController {

    private final UserMessageService userMessageService;

    /**
     * 获取未读通知
     *
     * @return 未读消息列表
     * @since 2025/8/22 13:10
     **/
    @GetMapping("/notifications/unread")
    public List<SimpleMessageVO> loadUnreadMessages() {
        return userMessageService.loadUnreadNotifications();
    }

    /**
     * 获取全部通知消息
     *
     * @param offset        分页偏移量
     * @param read          0:未读 1:已读 2:全部
     * @param searchContent 搜索内容
     * @return 符合条件的消息列表
     * @author ThackerayEnoch
     * @since 2025/8/22 13:14
     **/
    @GetMapping("/notifications")
    public List<NotificationVO> loadAllNotifications(@NotNull @RequestParam Integer offset,
                                                     @NotNull @RequestParam Integer read,
                                                     @RequestParam(required = false) String searchContent) {
        return userMessageService.loadAllNotifications(offset, read, searchContent);
    }

    /**
     * 获取通知数量
     *
     * @param read          0:未读 1:已读 2:全部
     * @param searchContent 搜索内容
     * @return 符合条件的消息数量
     * @author ThackerayEnoch
     * @since 2025/8/22 13:14
     **/
    @GetMapping("/notifications/count")
    public Integer getNotificationsCount(@RequestParam Integer read,
                                         @RequestParam(required = false) String searchContent) {
        return userMessageService.getNotificationsCount(read, searchContent);
    }

    /**
     * 标记通知为已读
     *
     * @param notificationIds 通知ID列表
     * @return 操作结果
     * @since 2025/8/22 13:15
     **/
    @PostMapping("/notifications/read")
    public String markNotificationsAsRead(@RequestParam @NotEmpty List<Long> notificationIds) {
        return userMessageService.markNotificationsAsRead(notificationIds);
    }

    /**
     * 删除通知
     *
     * @param ids 通知ID
     * @return 操作结果
     * @since 2025/8/22 13:15
     **/
    @PostMapping("/notifications/batch")
    public String deleteNotifications(@RequestBody @NotEmpty List<Long> ids) {
        return userMessageService.deleteNotifications(ids);
    }

    /**
     * 分页获取所有邮件
     *
     * @param offset        分页偏移量
     * @param read          0未读 1已读 2全部
     * @param searchContent 搜索内容
     * @author ThackerayEnoch
     * @since 2025/8/24 14:27
     **/
    @GetMapping("/mails")
    public List<MailVO> loadAllMails(@NotNull @RequestParam Integer offset,
                                     @NotNull @RequestParam Integer read,
                                     @RequestParam(required = false) String searchContent) {
        return userMessageService.loadAllMails(offset, read, searchContent);
    }

    /**
     * 分页获取所有邮件的总数
     *
     * @param read          0未读 1已读 2全部
     * @param searchContent 搜索内容
     * @author ThackerayEnoch
     * @since 2025/8/24 14:27
     **/
    @GetMapping("/mails/count")
    public Integer loadAllMailsCount(@NotNull @RequestParam Integer read,
                                     @RequestParam(required = false) String searchContent) {
        return userMessageService.loadAllMailsCount(read, searchContent);
    }

    /**
     * 获取邮件详情信息，带往来聊天
     *
     * @param id 顶级Mail的id
     * @author ThackerayEnoch
     * @since 2025/8/24 14:28
     **/
    @GetMapping("/mail")
    public MailDetailVO loadMailDetail(@RequestParam Long id) {
        return userMessageService.loadMailDetail(id);
    }

    /**
     * 发送邮件
     *
     * @param dto 数据对象
     * @return id 这次新发送邮件的id
     * @author ThackerayEnoch
     * @since 2025/8/24 14:36
     **/
    @PostMapping("/mail")
    public Long sendMail(@RequestBody @Valid SendMailDTO dto) {
        return userMessageService.sendMail(dto);
    }
}
