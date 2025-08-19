package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Admin里的题目管理部分VO
 * @author ThackerayEnoch
 * @since 2025/2/6 21:30
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdminProblemsVO {
    private Long id;
    private String displayId;
    private String title;
    private String creator;
    private Date createTime;
    private String modifier;
    private Date updateTime;
    private Boolean isRemote;
    private Integer status;
}
