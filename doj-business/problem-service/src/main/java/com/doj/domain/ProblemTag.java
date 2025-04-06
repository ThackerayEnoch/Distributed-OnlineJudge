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
public class ProblemTag {
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
    * 题目id
    */
    private Long problemId;

    /**
    * 标签id
    */
    private Long labelId;

    /**
    * 创建时间
    */
    private Date createTime;
}