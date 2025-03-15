package com.doj.pojo.domain;

import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ContestProblem {
    /**
    * 主键
    */
    private Long id;

    /**
    * 该题目在比赛中的顺序id
    */
    private Integer displayId;

    /**
    * 比赛id
    */
    private Long contestId;

    /**
    * 题目id
    */
    private Long problemId;

    private Date createTime;

    private Date updateTime;
}