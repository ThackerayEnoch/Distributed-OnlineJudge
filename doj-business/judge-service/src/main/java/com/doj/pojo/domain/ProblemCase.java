package com.doj.pojo.domain;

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
public class ProblemCase implements Serializable {
    private static final long serialVersionUID = 1L;
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
    * 题目id
    */
    private Long pid;
    /**
    * 测试样例的输入文件
    */
    private String input;
    /**
    * 测试样例的输出文件
    */
    private String output;
    /**
    * 该样例的OI得分
    */
    private Integer score;
    /**
    * subtask分组
    */
    private Integer groupName;
    /**
    * 0可用，1不可用
    */
    private Byte status;
    /**
    * 创建时间
    */
    private Date createTime;
    private Date updateTime;
}