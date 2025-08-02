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
public class UserIpStrategy {
    /**
    * 用户ID
    */
    private Long userId;

    private Object ipv4Mode;

    private Object ipv6Mode;

    /**
    * IP访问范围限制
    */
    private Object ipScope;

    /**
    * 1启用 0禁用
    */
    private Boolean isEnabled;

    /**
    * 备注
    */
    private String remark;

    /**
    * 创建者ID
    */
    private Long createdUserId;

    /**
    * 失效时间
    */
    private Date expireTime;

    /**
    * 更新时间
    */
    private Date updateTime;
}