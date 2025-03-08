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
public class ContestSolvedProblem {
    private Long id;

    /**
    * 比赛ID
    */
    private Long contestId;

    /**
    * 题目ID
    */
    private Long problemId;

    /**
    * 解决数量
    */
    private Integer solved;

    /**
    * 总提交 
    */
    private Integer total;

    private Date createTime;

    private Date updateTime;
}