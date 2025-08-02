package com.doj.domain;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.doj.enums.IpType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserIpWhitelist {
    /**
    * 记录ID
    */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
    * 用户ID
    */
    private Long userId;

    /**
    * 单个IP或CIDR（如 192.168.1.1 / 192.168.0.0/16 / 2001:db8::/32）
    */
    private String ipCidr;

    /**
    * IP类型
    */
    private IpType ipType;

    /**
    * 修改时间
    */
    private Date updateTime;
}