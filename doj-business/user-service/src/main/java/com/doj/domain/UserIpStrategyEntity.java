package com.doj.domain;

import java.util.Date;

import com.doj.enums.IpMode;
import com.doj.enums.IpScope;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserIpStrategyEntity {
    /**
    * 用户ID
    */
    private Long userId;

    private IpMode ipv4Mode;

    private IpMode ipv6Mode;

    private IpScope ipScope;

    /**
    * 1启用 0禁用
    */
    private Boolean isEnabled;

    private String remark;

    /**
    * 创建者ID
    */
    private Long createdUserId;

    /**
    * 更新时间
    */
    private Date updateTime;
    private Date expireTime;
}