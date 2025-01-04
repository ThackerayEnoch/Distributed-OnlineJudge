package com.doj.domain;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;
/**
 * ProblemStatistics实体类
 * @author ThackerayEnoch
 * @since 2025/1/2 14:28
 **/
@Data
public class ProblemStatistics implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
    * 记录id
    */
    private Integer id;
    /**
    * 题目id
    */
    private Long problemId;
    /**
    * 总提交数
    */
    private Integer submissionCount;
    /**
    * AC数量
    */
    private Integer acCount;
    /**
    * WA数量
    */
    private Integer waCount;
    /**
    * TLE数量
    */
    private Integer tleCount;
    /**
    * MLE数量
    */
    private Integer mleCount;
    /**
    * RE数量
    */
    private Integer reCount;
    /**
    * CE数量
    */
    private Integer ceCount;
    /**
    * 其他状态数量
    */
    private Integer otherCount;
    /**
    * OI模式提交次数
    */
    private Integer oiSubmissionCount;
    /**
    * OI模式平均得分
    */
    private Double oiAverageScore;
    /**
    * 上次更新时间
    */
    private Date updateTime;
}