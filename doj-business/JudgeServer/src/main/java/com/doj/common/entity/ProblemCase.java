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
public class ProblemCase implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer id;
    /**
    * 题目id
    */
    private Integer pid;
    /**
    * 测试样例的输入文件
    */
    private String input;
    /**
    * 测试样例的输出文件
    */
    private String output;
    /**
    * 0可用，1不可用
    */
    private Byte status;
    private Integer score;
    private Integer groupNum;
    /**
    * 创建时间
    */
    private Date createTime;
    private Date updateTime;
}