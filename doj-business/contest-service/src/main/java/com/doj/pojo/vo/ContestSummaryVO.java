package com.doj.pojo.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
public class ContestSummaryVO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private Long id;
    private String nickname;
    private String title;
    private Integer type;
    private String description;
    private Integer auth;
    private Boolean visible;
    private Integer total;
    private Date startTime;
    private Date endTime;
    private Date updateTime;
    private Long serverTime;
}
