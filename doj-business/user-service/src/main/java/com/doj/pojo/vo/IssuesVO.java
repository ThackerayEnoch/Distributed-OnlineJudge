package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author ThackerayEnoch
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IssuesVO {
    private Long id;
    private String title;
    private Integer status;
    private Integer priority;
    private String author;
    private Date date;
    private Integer comments;
    private List<String> labels;

    public void setLabels(String labels) {
        this.labels = List.of(labels != null ? labels.split(",") : new String[0]);
    }
}