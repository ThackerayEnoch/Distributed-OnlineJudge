package com.doj.domain;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author ThackerayEnoch
 */
@Data
public class Judge implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 提交id
     */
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
    private Integer cid;
    /**
     * oi排行榜得分
     */
    private Integer oiRankScore;
    /**
     * 提交时间
     */
    private Date createTime;
    /**
     * 修改时间
     */
    private Date updateTime;
}