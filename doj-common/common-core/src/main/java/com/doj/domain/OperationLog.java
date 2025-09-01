package com.doj.domain;

import java.io.Serializable;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OperationLog implements Serializable {
    /**
    * 记录ID
    */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
    * 操作类型
    */
    private String type;

    /**
    * 内容
    */
    private String content;

    /**
    * 操作人
    */
    private Long userId;

    /**
    * 昵称
    */
    private String name;

    /**
    * 操作时间
    */
    private Date operationTime;

    /**
    * 目标ID
    */
    private Long targetId;

    /**
    * 目标类型
    */
    private String targetType;

    /**
    * 操作人登录IP地址
    */
    private String ipAddress;

    /**
    * 本次请求状态
    */
    private Boolean status;

    /**
    * 备注
    */
    private String remark;

    /**
    * 创建时间
    */
    private Date createTime;

    /**
    * 更新时间
    */
    private Date updateTime;
}