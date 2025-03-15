package com.doj.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ContestProblem implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    /**
    * 主键
    */
    @TableId(type = IdType.AUTO)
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