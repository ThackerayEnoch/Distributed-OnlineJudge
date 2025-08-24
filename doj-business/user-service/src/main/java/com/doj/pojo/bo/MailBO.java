package com.doj.pojo.bo;

import com.doj.enums.MessageType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/24 14:19
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MailBO {
    private Long id;
    private MessageType type;
    private Long parentId;
    private Long userId;
    private Long receiver;
    private String author;
    private String receiverNickname;
    private String content;
    private String subject;
    private Boolean isRead;
    private Boolean isSent;
    private Integer priority;
    private Date createTime;
}
