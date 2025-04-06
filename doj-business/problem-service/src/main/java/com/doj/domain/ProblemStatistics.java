package com.doj.domain;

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
public class ProblemStatistics {
    private static final long serialVersionUID = 1L;
    /**
     * 记录id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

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
     * 版本号
     */
    private Integer version;

    /**
     * 上次更新时间
     */
    private Date updateTime;
}