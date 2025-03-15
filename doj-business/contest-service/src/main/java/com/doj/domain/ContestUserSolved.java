package com.doj.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ContestUserSolved implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    /**
    * 用户提交统计
    */
    private Long id;

    /**
    * 比赛id
    */
    private Long contestId;

    /**
    * 题目id
    */
    private Long problemId;

    /**
    * 用户id
    */
    private Long userId;

    /**
    * 是否已AC
    */
    private Boolean isSolved;

    /**
    * AC提交id
    */
    private Long solvedSubmitId;

    /**
    * 解决时间(距离比赛开始的秒数)
    */
    private Integer solvedTime;

    /**
    * OI模式最高得分
    */
    private Integer score;

    /**
    * 尝试次数
    */
    private Integer tries;

    /**
    * 罚时次数
    */
    private Integer penalty;
}