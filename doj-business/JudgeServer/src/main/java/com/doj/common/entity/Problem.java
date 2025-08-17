package com.doj.common.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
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
public class Problem implements Serializable {
    /**
     * 记录ID，从1000开始递增
     */
    private Long id;

    /**
     * 题目展示id
     */
    private String problemId;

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
     * 特判或交互程序代码
     */
    private String spjCode;

    /**
     * 特判或交互程序的语言
     */
    private String spjLanguage;

    /**
     * 选手程序的额外文件 json key：文件名 value：文件内容
     */
    private String userExtraFile;

    /**
     * 特判或交互程序的额外文件 json key：文件名 value：文件内容
     */
    private String judgeExtraFile;

    /**
     * 题目样例评测模式,default,subtask_lowest,subtask_average
     */
    private String judgeCaseMode;

    /**
     * 是否默认去除用户代码的文末空格
     */
    private Boolean isRemoveEndBlank;

    /**
     * 是否默认开启该题目的测试样例结果查看
     */
    private Boolean openCaseResult;

    /**
     * 题目测试数据的版本号
     */
    private String caseVersion;

    /**
     * 是否是上传zip评测数据的
     */
    private Boolean isUploadCase;

    /**
     * 最新修改题目的用户(uid)
     */
    private Integer modifiedUser;

    /**
     *
     */
    private Boolean isGroup;
    private Boolean isFileIo;
    private String ioReadFileName;
    private String ioWriteFileName;
    /**
     *
     */
    private Long gid;

    /**
     * 申请公开的进度：null为未申请，1为申请中，2为申请通过，3为申请拒绝
     */
    private Integer applyPublicProgress;

    /**
     * 题目创建人的uid
     */
    private Integer createdUser;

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