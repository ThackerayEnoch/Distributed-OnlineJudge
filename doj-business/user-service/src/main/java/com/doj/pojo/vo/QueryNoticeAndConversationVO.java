package com.doj.pojo.vo;

import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * @author ThackerayEnoch
 * @since 2025/12/23 19:07
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QueryNoticeAndConversationVO implements Serializable {
    private List<Long> notifications;
    private Boolean existUnreadMessage;
}
