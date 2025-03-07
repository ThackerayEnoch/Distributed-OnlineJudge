package com.doj.pojo.domain;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserSolvedProblem {
    @TableId(type = IdType.AUTO)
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
    * 提交id
    */
    private Long submitId;

    /**
    * 是否AC
    */
    private Boolean isSolved;
    private Long solvedSubmitId;

    private Date solvedTime;

    /**
    * OI得分
    */
    private Integer score;

    private Date createTime;

    private Date updateTime;
}