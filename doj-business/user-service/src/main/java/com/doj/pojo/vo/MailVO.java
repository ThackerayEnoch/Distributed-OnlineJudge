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
 * @since 2025/8/24 13:48
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MailVO implements Serializable {
    private Long id;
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
