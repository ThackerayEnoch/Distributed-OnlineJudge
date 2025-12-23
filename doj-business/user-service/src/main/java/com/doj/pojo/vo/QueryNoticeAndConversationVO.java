package com.doj.pojo.vo;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author ThackerayEnoch
 * @since 2025/12/23 19:07
 */
@Data
@Builder
public class QueryNoticeAndConversationVO {
    private List<Long> notifications;
    private Boolean existUnreadMessage;
}
