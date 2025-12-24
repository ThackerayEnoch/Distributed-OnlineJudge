package com.doj.pojo.vo;

import com.doj.domain.IssueTimeline;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IssueVO implements Serializable {
    private Long id;
    private String title;
    private String content;
    private Integer status;
    private Integer priority;
    private String author;
    private Date date;
    private Boolean visible;
    private List<String> labels;
    private List<CommentVO> comments;
    private List<IssueTimeline> issueTimelines;
}