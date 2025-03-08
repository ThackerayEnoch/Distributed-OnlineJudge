package com.doj.domain;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 *
 * 用户信息
 * @author ThackerayEnoch
 */
@Data
public class UserInfo implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private Integer uid;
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
    * 0可用，1不可用
    */
    private Integer status;

    private Date createTime;

    private Date updateTime;
    private String id;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}