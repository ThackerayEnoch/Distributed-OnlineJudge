package com.doj.pojo.vo;

import cn.hutool.core.date.DateTime;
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
 * @since 2025/3/29 14:13
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminNoticesVO implements Serializable {
    private Long id;
    private String title;
    private String content;
    private String author;
    private String lastUpdater;
    private Date createTime;
    private Date  updateTime;
}
