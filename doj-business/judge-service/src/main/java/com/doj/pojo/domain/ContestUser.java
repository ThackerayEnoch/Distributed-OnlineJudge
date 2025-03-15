package com.doj.pojo.domain;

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
public class ContestUser {
    /**
    * 记录id
    */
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

    private Date createTime;

    private Date updateTime;
}