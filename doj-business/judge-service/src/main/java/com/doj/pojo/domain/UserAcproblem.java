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
public class UserAcproblem implements Serializable {
    private static final long serialVersionUID = 1L;
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
    * 用户id
    */
    private Long uid;
    /**
    * ac题目id
    */
    private Long pid;
    /**
    * 提交id
    */
    private Long submitId;
    private Date createTime;
    private Date updateTime;
}