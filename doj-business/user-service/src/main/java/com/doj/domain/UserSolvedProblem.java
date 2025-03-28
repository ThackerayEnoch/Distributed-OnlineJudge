package com.doj.domain;

import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserSolvedProblem {
    private Long id;

    /**
    * 用户id
    */
    private Long userId;

    /**
    * 题目id
    */
    private Long problemId;

    /**
    * AC提交id
    */
    private Long submitId;

    /**
    * 是否AC
    */
    private Boolean isSolved;

    /**
    * AC时间
    */
    private Date solvedTime;

    /**
    * OI最高得分
    */
    private Integer score;

    private Date createTime;

    private Date updateTime;
}