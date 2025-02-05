package com.doj.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Perm implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
    * 记录id
    */
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
    * 权限名
    */
    private String name;
    /**
    * 权限介绍
    */
    private String description;
    /**
    * 单个权限字符串
    */
    private String perm;
    /**
    * 权限类型，MENU是菜单项，API是API权限
    */
    private Object type;
    /**
    * 父级菜单
    */
    private Long parentId;
    /**
    * 0不可用，1可用
    */
    private Boolean status;
    /**
    * 创建时间
    */
    private Date createTime;
    /**
    * 更新时间
    */
    private Date updateTime;
}