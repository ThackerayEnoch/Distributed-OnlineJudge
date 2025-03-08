package com.doj.common.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Contest implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    /**
    * 创建者id
    */
    private Long uid;
    /**
    * 比赛创建者的昵称
    */
    private String author;
    /**
    * 比赛标题
    */
    private String title;
    /**
    * Acm赛制或者Rating
    */
    private Integer type;
    /**
    * 比赛来源，原创为0，克隆赛为比赛id
    */
    private Integer source;
    /**
    *  	0为公开赛，1为私有赛（有密码），3为保护赛（有密码）。
    */
    private Integer auth;
    /**
    * 比赛密码
    */
    private String pwd;
    /**
    * 开始时间
    */
    private Date startTime;
    /**
    * 结束时间
    */
    private Date endTime;
    /**
    * 比赛时长（s）
    */
    private Integer duration;
    /**
    * 比赛说明
    */
    private String description;
    /**
    * 是否开启封榜
    */
    private Boolean sealRank;
    /**
    *  	封榜起始时间，一直到比赛结束，不刷新榜单。
    */
    private Date sealRankTime;
    /**
    * -1为未开始，0为进行中，1为已结束
    */
    private Integer status;
    /**
    * 是否可见
    */
    private Boolean visible;
    /**
    * 是否打开打印功能
    */
    private Boolean openPrint;
    /**
    * 是否开启账号限制
    */
    private Boolean openAccountLimit;
    /**
    * 账号限制规则
    */
    private String accountLimitRule;
    /**
    * 排行榜显示（username、nickname、realname）
    */
    private String rankShowName;
    /**
    * 打星用户列表
    */
    private String starAccount;
    /**
    * 是否开放赛外榜单
    */
    private Boolean openRank;
    /**
    * 比赛结束是否自动解除封榜,自动转换成真实榜单
    */
    private Boolean autoRealRank;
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