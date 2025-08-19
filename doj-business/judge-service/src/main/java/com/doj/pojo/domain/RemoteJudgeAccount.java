package com.doj.pojo.domain;

import java.io.Serializable;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RemoteJudgeAccount implements Serializable {
    private Long id;

    /**
    * vjudge交题的oj名字
    */
    private String oj;

    /**
    * vjudge登录的账号
    */
    private String username;

    /**
    * vjudge登录的密码
    */
    private String password;

    /**
    * 0可以，1不可用
    */
    private Boolean status;

    /**
    * 添加人
    */
    private Long creator;

    private Boolean isValid;

    /**
    * 创建时间
    */
    private Date createTime;

    /**
    * 更新时间
    */
    private Date updateTime;
}