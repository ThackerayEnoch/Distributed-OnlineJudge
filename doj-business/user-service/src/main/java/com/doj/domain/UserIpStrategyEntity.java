package com.doj.domain;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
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
@TableName("user_ip_strategy")
public class UserIpStrategyEntity {
    /**
    * 用户ID
    */
    @TableId(type = IdType.AUTO)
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