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
 * @since 2025/8/22 20:12
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SimpleMessageVO implements Serializable {
    Long id;
    String subject;
    String content;
    String author;
    Integer priority;
    Boolean isRead;
    Date createTime;
}
