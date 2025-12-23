package com.doj.pojo.vo;

import lombok.Builder;
import lombok.Data;

/**
 * @description:
 * @author: ThackerayEnoch
 * @time: 2025/12/23 13:55
 */
@Data
@Builder
public class ConversationMessageVO {
    private Long id;
    private String content;
    private Boolean isFromAdmin;
    private String nickname;
    private String createTime;
}
