package com.doj.pojo.vo;

import lombok.Data;

/**
 * 题目和其统计数据DTO
 *
 * @author ThackerayEnoch
 * @since 2025/1/2 14:32
 */
@Data
public class ProblemAndStatisticsVO {
    private Long id;
    /**
     * 题目id
     */
    private String displayId;

    /**
     * 题目标题
     */
    private String title;

    /**
     * 难度
     */
    private int difficulty;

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
    private Float oiAverageScore;

    /**
     * 用户是否已做
     */
    private boolean hasDo;

}
