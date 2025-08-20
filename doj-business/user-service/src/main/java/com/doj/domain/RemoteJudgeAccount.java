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
public class RemoteJudgeAccount implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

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
    * 1可用，0不可用(判题中)
    */
    private Boolean status;

    /**
    * 是否有效
    */
    private Boolean isValid;

    /**
    * 是否是私有账号
    */
    private Boolean isPrivate;

    /**
    * 添加人
    */
    private Long creator;

    /**
    * 创建时间
    */
    private Date createTime;

    /**
    * 更新时间
    */
    private Date updateTime;
}