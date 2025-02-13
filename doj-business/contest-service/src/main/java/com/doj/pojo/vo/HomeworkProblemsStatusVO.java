package com.doj.pojo.vo;

import lombok.Data;

@Data
public class HomeworkProblemsStatusVO {
    private int displayId;
    private int problemId;
    private String title;
    private int totalSubmitCount;
    private int totalAcceptCount;
}
