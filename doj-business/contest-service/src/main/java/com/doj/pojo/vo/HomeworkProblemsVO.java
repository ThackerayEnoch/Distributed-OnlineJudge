package com.doj.pojo.vo;

import lombok.Data;


@Data
public class HomeworkProblemsVO {
    private Integer displayId;
    private Long problemId;
    private Boolean isSolved;
    private String title;
    private Integer totalSubmit;
    private Integer totalSolved;
}