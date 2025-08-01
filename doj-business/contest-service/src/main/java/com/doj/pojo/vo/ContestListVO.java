package com.doj.pojo.vo;

import lombok.Data;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/7/26 21:51
 */
@Data
public class ContestListVO {
    private Long id;
    private Long uid;
    private String nickname;
    private String title;
    private String description;
    private Integer auth;
    private Boolean visible;
    private Integer total;
    private Integer solved;
    private String startTime;
    private String endTime;
}
