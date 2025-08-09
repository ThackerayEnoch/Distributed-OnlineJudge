package com.doj.domain;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class ProblemCase {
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
    private Integer groupNum;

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