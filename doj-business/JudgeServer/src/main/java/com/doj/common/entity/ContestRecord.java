package com.doj.common.entity;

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
public class ContestRecord {
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
    * 比赛id
    */
    private Long contestId;

    /**
    * 用户id
    */
    private Long userId;

    /**
    * 题目id
    */
    private Long problemId;

    /**
    * 比赛中题目id
    */
    private Integer cpid;

    /**
    * 用户昵称
    */
    private String nickname;

    /**
    * 提交id，用于可重判
    */
    private Long submitId;

    /**
    * 比赛展示的id
    */
    private String displayId;

    /**
    * 提交结果，0表示未已AC通过不罚时，1表示AC通过，-1为未AC通过算罚时
    */
    private Integer status;

    /**
    * 具体提交时间
    */
    private Date submitTime;

    private Integer time;

    /**
    * OI比赛得分
    */
    private Integer score;

    /**
    * 提交的程序运行耗时
    */
    private Integer useTime;

    /**
    * AC是否已校验
    */
    private Boolean checked;

    private Date createTime;

    private Date updateTime;
}