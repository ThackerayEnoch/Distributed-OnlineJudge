package com.doj.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ContestUser implements Serializable {
    private static final long serialVersionUID = 1L;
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