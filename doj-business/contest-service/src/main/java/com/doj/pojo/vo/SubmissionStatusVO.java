package com.doj.pojo.vo;

import lombok.Data;

import java.util.Date;

@Data
public class SubmissionStatusVO {
    private Long submitId;
    private Long contestId;
    private Long displayId;
    private Long problemId;
    private Long userId;
    private String title;
    private String nickname;
    private Integer status;
    private Boolean share;
    private Integer time;
    private Integer memory;
    private Integer length;
    private String language;
    private String judger;
    private Integer oiRankScore;
    private Date createTime;
}
