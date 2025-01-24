package com.doj.pojo.vo;

import lombok.Data;

/**
 * 获取全部作业的VO
 * @author ThackerayEnoch
 * @since 2025/1/24 19:57
 */
@Data
public class HomeworksVO {
    private Long id;
    private Long uid;
    private String nickname;
    private String title;
    private String description;
    private Integer auth;
    private String startTime;
    private String endTime;
}
