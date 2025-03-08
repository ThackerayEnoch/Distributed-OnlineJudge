package com.doj.domain;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LoginLog {
    /**
    * 记录id
    */
    @TableId(type = IdType.AUTO)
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
    private Boolean loginStatus;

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