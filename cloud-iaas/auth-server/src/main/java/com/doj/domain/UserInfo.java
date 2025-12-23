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
public class UserInfo implements Serializable {
    private static final long serialVersionUID = 1L;
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
    * 用户名
    */
    private String username;

    /**
    * 密码
    */
    private String password;

    /**
    * 昵称
    */
    private String nickname;

    /**
    * 学校
    */
    private String school;

    /**
    * 专业
    */
    private String course;

    /**
    * 学号
    */
    private String number;

    /**
    * 真实姓名
    */
    private String realname;

    /**
    * 邮箱
    */
    private String email;

    /**
    * 头像地址
    */
    private String avatar;

    /**
    * 个性签名
    */
    private String signature;

    /**
    * 头衔、称号
    */
    private String titleName;

    /**
    * 头衔、称号的颜色
    */
    private String titleColor;

    /**
    * 是否登录过
    */
    private Boolean isLoggedIn;

    /**
    * 0可用，1不可用
    */
    private Boolean status;

    /**
    * 过期时间
    */
    private Date expireTime;

    /**
    * 创建时间
    */
    private Date createTime;

    /**
    * 修改时间
    */
    private Date updateTime;
}