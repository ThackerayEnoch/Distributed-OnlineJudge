package com.doj.pojo.vo;

import lombok.Data;

import java.io.Serializable;


/**
 * @author ThackerayEnoch
 */
@Data
public class ContestProblemsVO implements Serializable {
    private Integer displayId;
    private Long problemId;
    private Boolean isSolved;
    private String title;
    private Integer totalSubmit;
    private Integer totalSolved;
}