package com.doj.pojo.vo;

import lombok.*;

import java.io.Serializable;
import java.util.Date;

/**
 * @author ThackerayEnoch
 * @since 2025/12/22 20:39
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ContestNoticeVO implements Serializable {
    private Long id;
    private String title;
    private String content;
    private Date createTime;
    private String author;
}
