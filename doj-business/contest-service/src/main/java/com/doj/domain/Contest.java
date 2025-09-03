package com.doj.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * @author ThackerayEnoch
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Contest implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
    * 创建者id
    */
    private Long uid;
    /**
    * 比赛标题
    */
    private String title;
    /**
    * Acm赛制或者Rating
    */
    private Integer type;
    private Integer contestType;
    /**
    * 比赛来源，原创为0，克隆赛为比赛id
    */
    private Integer source;
    /**
    * 描述
    */
    private String description;
    private Boolean isHideAdminUser;
    /**
    *  	0为公开赛，1为私有赛（有密码），3为保护赛（有密码）。
    */
    private Integer auth;
    /**
    * 比赛密码
    */
    private String password;
    /**
    * 开始时间
    */
    private Date startTime;
    /**
    * 结束时间
    */
    private Date endTime;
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
    private Boolean duplicateCheck;
    /**
    * 比赛结束是否自动解除封榜,自动转换成真实榜单
    */
    private Boolean autoRealRank;
    /**
    * 是否为班级内
    */
    private Boolean isGroup;
    private Long groupId;
    private Date createTime;
    private Date updateTime;
    private Integer oldId;
}