package com.doj.pojo.dto;

import lombok.Data;

/**
 * 作业DTO
 * @author ThackerayEnoch
 * @since 2025/1/24 20:08
 */
@Data
public class HomeworkDTO {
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
