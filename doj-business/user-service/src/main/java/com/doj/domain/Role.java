package com.doj.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Role implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
    * 记录id
    */
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
    * 角色名
    */
    private String role;
    /**
    * 角色编码
    */
    private String code;
    /**
    * 描述
    */
    private String description;
    /**
    * 是否可用 0不可用 1可用
    */
    private Byte status;
    /**
    * 创建时间
    */
    private Date createTime;
    /**
    * 更新时间
    */
    private Date updateTime;
}