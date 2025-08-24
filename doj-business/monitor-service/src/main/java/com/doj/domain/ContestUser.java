package com.doj.domain;

import java.util.Date;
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