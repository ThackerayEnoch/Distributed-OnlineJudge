package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @author ThackerayEnoch
 * @since 2025/3/29 13:55
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NoticeVO implements Serializable {
    private Long id;
    private String title;
    private String content;
    private String author;
    private Long authorId;
    private Date createTime;
}
