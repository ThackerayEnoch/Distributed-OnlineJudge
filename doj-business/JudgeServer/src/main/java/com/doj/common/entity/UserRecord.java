package com.doj.common.entity;

import java.io.Serializable;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserRecord implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer id;
    /**
    * 用户id
    */
    private Integer uid;
    /**
    *  	Cf得分，未参加过默认为1500
    */
    private Integer rating;
    private Date createTime;
    private Date updateTime;
}