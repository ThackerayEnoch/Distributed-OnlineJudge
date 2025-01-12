package com.doj.common.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class JudgeCase implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;
    /**
     * 提交id
     */
    private Long submitId;

    /**
     * 题目id
     */
    private Long problemId;

    /**
     * 用户id
     */
    private Long userId;

    /**
     * 单个样例测评结果
     */
    private Integer status;

    /**
     * 测试样例id
     */
    private Integer caseId;

    /**
     * 运行时间
     */
    private Integer time;

    /**
     * 运行内存
     */
    private Integer memory;

    /**
     * default,subtask_lowest,subtask_average
     */
    private String mode;

    /**
     * 排序
     */
    private Integer seq;

    /**
     * subtask分组的组号
     */
    private Integer groupNum;

    /**
     * IO得分
     */
    private Integer score;

    /**
     * 样例输入的文件名
     */
    private String inputData;

    /**
     * 样例输出的文件名
     */
    private String outputData;

    /**
     * 暂时用做信息提示
     */
    private String userOutput;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /**
     * 修改时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
}