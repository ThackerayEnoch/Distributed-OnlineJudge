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
public class UserAcproblem implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer id;
    /**
    * 用户id
    */
    private Integer uid;
    /**
    * ac题目id
    */
    private Integer pid;
    /**
    * 提交id
    */
    private Integer submitId;
    private Date createTime;
    private Date updateTime;
}