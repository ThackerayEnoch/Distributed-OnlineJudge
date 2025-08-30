package com.doj.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * @author ThackerayEnoch
 */
@Data
@TableName("user_info")
public class LoginAuthUser implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    /**
    * 序号
    */
    private Long id;
    /**
    * 用户名 全小写用于登录
    */
    private String username;
    /**
     * 昵称
     */
    private String nickname;
    /**
    * 密码
    */
    private String password;
    /**
    * 用户邮箱
    */
    private String email;
    /**
    用户状态 0:封禁 1:可用
    * */
    private Integer status;

    private Date expireTime;

    private Boolean isLoggedIn;

}