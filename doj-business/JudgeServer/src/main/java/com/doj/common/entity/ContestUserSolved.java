package com.doj.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author ThackerayEnoch
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ContestUserSolved {
    /**
    * 用户提交统计
    */
    @TableId(type = IdType.AUTO)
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

    private Long solvedSubmitId;

    /**
    * OI模式最高得分
    */
    private Integer score;

    /**
    * 解决时间(距离比赛开始的秒数)
    */
    private Integer solvedTime;

    /**
    * 尝试次数
    */
    private Integer tries;

    /**
    * 罚时次数
    */
    private Integer penalty;
}