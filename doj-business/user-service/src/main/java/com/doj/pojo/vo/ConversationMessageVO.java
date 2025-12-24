package com.doj.pojo.vo;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @description:
 * @author: ThackerayEnoch
 * @time: 2025/12/23 13:55
 */
@Data
@Builder
public class ConversationMessageVO implements Serializable {
    private Long id;
    private String content;
    private Boolean isFromAdmin;
    private String nickname;
    private String createTime;
}
