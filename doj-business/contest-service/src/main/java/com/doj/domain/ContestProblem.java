package com.doj.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ContestProblem implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
    * 主键
    */
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
    * 该题目在比赛中的顺序id
    */
    private String displayId;
    /**
    * 比赛id
    */
    private Long contestId;
    /**
    * 题目id
    */
    private Long problemId;
    private String displayTitle;
    /**
    * 气球颜色
    */
    private String color;
    private Date createTime;
    private Date updateTime;
}