package com.doj.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ContestUser implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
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