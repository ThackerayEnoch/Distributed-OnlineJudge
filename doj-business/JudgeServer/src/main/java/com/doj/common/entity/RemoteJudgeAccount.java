package com.doj.common.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
@Data
public class RemoteJudgeAccount implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer id;
    /**
    * vjudge交题的oj名字
    */
    private String oj;
    /**
    * vjudge登录的账号
    */
    private String username;
    /**
    * vjudge登录的密码
    */
    private String password;
    /**
    * 0可以，1不可用
    */
    private Integer status;
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /**
     * 修改时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
}