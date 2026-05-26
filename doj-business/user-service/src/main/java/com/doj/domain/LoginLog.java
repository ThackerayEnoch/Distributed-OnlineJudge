package com.doj.domain;

import java.io.Serializable;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class LoginLog implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
    * 记录id
    */
    private Long id;

    /**
    * 用户id
    */
    private Long userId;

    /**
    * 用户名
    */
    private String username;

    /**
    * 访问ip
    */
    private String ip;

    /**
    * 是否登录成功
    */
    private Byte loginStatus;

    /**
    * 登录失败原因
    */
    private String failureReason;

    /**
    * 用户访问浏览器参数
    */
    private String userAgent;

    /**
    * 创建时间
    */
    private Date loginTime;
}