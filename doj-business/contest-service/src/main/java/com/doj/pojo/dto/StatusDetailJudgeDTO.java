package com.doj.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class StatusDetailJudgeDTO {
    private Long id;
    private Long pId;
    private Integer status;
    private Integer time;
    private Integer memory;
    private Integer length;
    private Integer score;
    private String title;
    private String createTime;
    private String nickname;
    private String language;
    private String code;
    private String errorMessage;
}
