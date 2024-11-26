package com.doj.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 *
 * 用户信息
 * 适用于SpringDataJPA
 * @author ThackerayEnoch
 */
@Schema
@Data
@Entity
@Table(name = "user_info")
@NoArgsConstructor
public class UserInfoEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    /**
    * 用户ID
    */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)//自增长
    @Column(name = "uid")
    private Integer uid;
    /**
    * 用户名
    */
    @Column(name = "username")
    private String username;
    /**
    * 密码
    */
    @Column(name = "password")
    private String password;
    /**
    * 昵称
    */
    @Column(name = "nickname")
    private String nickname;
    /**
    * 学校
    */
    @Column(name = "school")
    private String school;
    /**
    * 专业
    */
    @Column(name = "course")
    private String course;
    /**
    * 学号
    */
    @Column(name = "number")
    private String number;
    /**
    * 真实姓名
    */
    @Column(name = "realname")
    private String realname;
    /**
    * 邮箱
    */
    @Column(name = "email")
    private String email;
    /**
    * 头像地址
    */
    @Column(name = "avatar")
    private String avatar;
    /**
    * 个性签名
    */
    @Column(name = "signature")
    private String signature;
    /**
    * 头衔、称号
    */
    @Column(name = "title_name")
    private String titleName;
    /**
    * 头衔、称号的颜色
    */
    @Column(name = "title_color")
    private String titleColor;
    /**
    * 0可用，1不可用
    */
    @Column(name = "status")
    private Integer status;
    /**
    * 创建时间
    */
    @Column(name = "gmt_create")
    private Date gmtCreate;
    /**
    * 修改时间
    */
    @Column(name = "gmt_modified")
    private Date gmtModified;
}