package com.doj.common.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class ProblemStatistics implements Serializable {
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
    private Integer version;
    /**
     * 修改时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
}