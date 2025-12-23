package com.doj.pojo.vo;

import lombok.Builder;
import lombok.Data;

/**
 * @description:
 * @author: ThackerayEnoch
 * @time: 2025/12/23 13:29
 */
@Data
@Builder
public class AdminConversationVO {
    private Long id;
    private Long userId;
    private String userNickname;
    private String lastMessageContent;
    private String lastTime;
    private Integer unreadCount;
}
