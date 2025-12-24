package com.doj.pojo.vo;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @description:
 * @author: ThackerayEnoch
 * @time: 2025/12/23 13:29
 */
@Data
@Builder
public class AdminConversationVO implements Serializable {
    private Long id;
    private Long userId;
    private String userNickname;
    private String lastMessageContent;
    private String lastTime;
    private Integer unreadCount;
}
