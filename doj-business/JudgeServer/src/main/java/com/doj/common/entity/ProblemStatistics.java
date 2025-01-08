package com.doj.common.entity;

import java.io.Serializable;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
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
    private Integer version;
    /**
    * 上次更新时间
    */
    private Date updateTime;
}