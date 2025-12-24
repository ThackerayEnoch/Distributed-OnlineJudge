package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/22 13:08
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NotificationVO implements Serializable {
    Long id;
    String subject;
    String content;
    String author;
    Long authorId;
    String toName;
    Integer toId;
    Integer priority;
    Boolean isRead;
    Boolean isNotification;
    Boolean isSent;
    Date createTime;
}
