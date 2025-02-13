package com.doj.pojo.vo;

import lombok.Data;


@Data
public class PersonalHomeworkProblemsVO {
    private int displayId;
    private int problemId;
    private String title;
    private int submitCount;
    private int acceptCount;
}