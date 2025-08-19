package com.doj.pojo.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 前端Problem展示DTO类
 * @author ThackerayEnoch
 * @since 2025/1/4 21:02
 */
@Data
public class ProblemVO implements Serializable {
    private Long id;
    /**
     * 题目展示id
     */
    private String displayId;
    /**
     * 默认为default、其他值有spj、interactive
     */
    private String judgeMode;
    /**
     * 题目标题
     */
    private String title;
    /**
     * 题目类型 0为ACM,1为OI
     */
    private Integer type;
    /**
     * 时间限制(ms)，默认为c/c++限制,其它语言为2倍
     */
    private Integer timeLimit;
    /**
     * 空间限制(mB)，默认为c/c++限制,其它语言为2倍
     */
    private Integer memoryLimit;
    /**
     * 栈限制(mb)，默认为128
     */
    private Integer stackLimit;
    /**
     * 内容描述
     */
    private String description;
    /**
     * 输入描述
     */
    private String input;
    /**
     * 输出描述
     */
    private String output;
    /**
     * 题面输入样例，不纳入评测数据
     */
    private String inputExamples;
    /**
     * 题面输出样例，不纳入评测数据
     */
    private String outputExamples;
    /**
     * 题目来源（比赛id），默认为旧OJ,可能为爬虫vj
     */
    private Integer source;
    /**
     * 题目难度，0简单，1中等，2困难
     */
    private Integer difficulty;
    /**
     * 备注 提醒
     */
    private String hint;
    /**
     * 默认为1公开，2为私有，3为比赛中。
     */
    private Integer auth;
    /**
     * 当该题目为io题目时的分数 默认为100
     */
    private Integer ioScore;
    /**
     * 该题目对应的相关提交代码，用户是否可用分享
     */
    private Boolean codeShare;
    /**
     * 选手程序的额外文件 json key：文件名 value：文件内容
     */
    private String userExtraFile;
    /**
     * 是否默认去除用户代码的文末空格
     */
    private Boolean isRemoveEndBlank;
    /**
     * 是否默认开启该题目的测试样例结果查看
     */
    private Boolean openCaseResult;
    /**
     * 最新修改题目的用户(uid)
     */
    private Integer modifiedUser;

    private Integer createdUser;
    /**
     * 竞赛下允许提交语言
     */
    private List<Integer> allowLanguages;
    /**创建人*/
    private String nickname;
    /**
     * 创建时间
     */
    private Date createTime;
    /**
     * 修改时间
     */
    private Date updateTime;

    private Boolean isRemote;

    private List<TagVO> tags;
}
