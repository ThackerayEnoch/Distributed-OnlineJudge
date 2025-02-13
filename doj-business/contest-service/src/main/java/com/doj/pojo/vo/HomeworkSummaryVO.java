package com.doj.pojo.vo;

import lombok.Data;

@Data
public class HomeworkSummaryVO {
    private Long id;
    private String nickname;
    private String title;
    private Long type;
    private String description;
    private Integer auth;
    private Integer total;
    private Integer solved;
    private String startTime;
    private String endTime;
    private String updateTime;
}
