package com.doj.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class Problem implements Serializable {
    /**
     * 记录ID，从1000开始递增
     */
    @TableId(type = IdType.AUTO)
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
     * 是否是远程题目
     */
    private Boolean isRemote;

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
    private Long modifiedUser;

    /**
     *
     */
    private Boolean isGroup;

    /**
     *
     */
    private Long gid;

    /**
     * 是否是file io自定义输入输出文件模式
     */
    private Boolean isFileIo;

    /**
     * 题目指定的file io输入文件的名称
     */
    private String ioReadFileName;

    /**
     * 题目指定的file io输出文件的名称
     */
    private String ioWriteFileName;

    /**
     * 题目创建人的uid
     */
    private Long createdUser;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 修改时间
     */
    private Date updateTime;
}