package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @author ThackerayEnoch
 * @since 2025/3/29 13:57
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NoticesVO implements Serializable {
    private Long id;
    private String title;
    private String author;
    private Date createTime;
}
