package com.doj.common.entity;

import java.util.Date;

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
public class ContestSolvedProblem {
    @TableId(type = IdType.AUTO)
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