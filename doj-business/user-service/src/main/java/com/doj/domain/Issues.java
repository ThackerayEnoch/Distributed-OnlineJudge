package com.doj.domain;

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
public class Issues {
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
    * 标题
    */
    private String title;

    /**
    * 描述
    */
    private String description;

    /**
    * 状态
    */
    private Integer status;

    /**
    * 是否可见
    */
    private Boolean visible;

    /**
    * 优先级
    */
    private Integer priority;

    /**
    * 创建时间
    */
    private Date createTime;

    /**
    * 更新时间
    */
    private Date updateTime;
}