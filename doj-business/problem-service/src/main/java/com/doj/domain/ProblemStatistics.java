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

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Long getProblemId() {
        return problemId;
    }

    public void setProblemId(Long problemId) {
        this.problemId = problemId;
    }

    public Integer getSubmissionCount() {
        return submissionCount;
    }

    public void setSubmissionCount(Integer submissionCount) {
        this.submissionCount = submissionCount;
    }

    public Integer getAcCount() {
        return acCount;
    }

    public void setAcCount(Integer acCount) {
        this.acCount = acCount;
    }

    public Integer getWaCount() {
        return waCount;
    }

    public void setWaCount(Integer waCount) {
        this.waCount = waCount;
    }

    public Integer getTleCount() {
        return tleCount;
    }

    public void setTleCount(Integer tleCount) {
        this.tleCount = tleCount;
    }

    public Integer getMleCount() {
        return mleCount;
    }

    public void setMleCount(Integer mleCount) {
        this.mleCount = mleCount;
    }

    public Integer getReCount() {
        return reCount;
    }

    public void setReCount(Integer reCount) {
        this.reCount = reCount;
    }

    public Integer getCeCount() {
        return ceCount;
    }

    public void setCeCount(Integer ceCount) {
        this.ceCount = ceCount;
    }

    public Integer getOtherCount() {
        return otherCount;
    }

    public void setOtherCount(Integer otherCount) {
        this.otherCount = otherCount;
    }

    public Integer getOiSubmissionCount() {
        return oiSubmissionCount;
    }

    public void setOiSubmissionCount(Integer oiSubmissionCount) {
        this.oiSubmissionCount = oiSubmissionCount;
    }

    public Double getOiAverageScore() {
        return oiAverageScore;
    }

    public void setOiAverageScore(Double oiAverageScore) {
        this.oiAverageScore = oiAverageScore;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}