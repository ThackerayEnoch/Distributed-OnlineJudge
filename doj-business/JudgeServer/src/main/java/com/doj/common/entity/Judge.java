package com.doj.common.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class Judge implements Serializable {
    @TableField(exist = false)
    private Boolean isRejudge;
    /**
     * 提交id
     */
    @TableId(type = IdType.AUTO)
    private Long submitId;

    /**
     * 题目展示id
     */
    private String displayPid;

    /**
     * 题目id
     */
    private Long pId;

    /**
     * 用户id
     */
    private Long uId;

    /**
     * 用户昵称
     */
    private String nickname;

    /**
     * 判题结果
     */
    private Integer status;

    /**
     * 是否分享
     */
    private Boolean share;

    /**
     * 编译错误或提醒
     */
    private String errorMessage;

    /**
     * 运行时间
     */
    private Integer time;

    /**
     * 所耗内存
     */
    private Integer memory;

    /**
     * 代码长度
     */
    private Integer length;

    /**
     * 代码
     */
    private String code;

    /**
     * 代码语言
     */
    private String language;

    /**
     * 比赛中 题目id
     */
    private Integer cpid;

    /**
     * 判题机ip
     */
    private String judger;

    /**
     * 提交者ip
     */
    private String ip;

    /**
     * 题目来源的比赛id，默认0
     */
    private Long cid;

    /**
     * oi排行榜得分
     */
    private Integer oiRankScore;

    /**
     * IO判题则不为空
     */
    private Integer score;

    /**
     * 团队id，不为团队内提交则为null
     */
    private Long gid;

    /**
     * vjudge判题在其它oj的提交id
     */
    private Long vjudgeSubmitId;

    /**
     * vjudge判题在其它oj的提交用户名
     */
    private String vjudgeUsername;

    /**
     * vjudge判题在其它oj的提交账号密码
     */
    private String vjudgePassword;

    /**
     * 是否为人工评测
     */
    private Boolean isManual;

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