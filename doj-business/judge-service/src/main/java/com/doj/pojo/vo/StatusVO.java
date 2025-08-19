package com.doj.pojo.vo;

import lombok.Data;

import java.util.Date;

/**
 * 判题状态VO
 * @author ThackerayEnoch
 * @since 2025/1/4 15:38
 */
@Data
public class StatusVO {
        /**
     * 提交id
     */
    private Long submitId;
    /**
     * 题目title
     */
    private String title;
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
     * 代码语言
     */
    private String language;
    /**
     * 判题机ip
     */
    private String judger;
    /**
     * oi排行榜得分
     */
    private Integer oiRankScore;
    /**
     * 提交时间
     */
    private Date createTime;
}
