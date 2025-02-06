package com.doj.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

import java.util.Date;

public class Problem {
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
    private Byte codeShare;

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
    private Byte isRemoveEndBlank;

    /**
     * 是否默认开启该题目的测试样例结果查看
     */
    private Byte openCaseResult;

    /**
     * 题目测试数据的版本号
     */
    private String caseVersion;

    /**
     * 是否是上传zip评测数据的
     */
    private Byte isUploadCase;

    /**
     * 最新修改题目的用户(uid)
     */
    private Integer modifiedUser;

    /**
     *
     */
    private Boolean isGroup;

    /**
     *
     */
    private Long gid;

    /**
     * 申请公开的进度：null为未申请，1为申请中，2为申请通过，3为申请拒绝
     */
    private Integer applyPublicProgress;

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
    private Integer createdUser;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 修改时间
     */
    private Date updateTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDisplayId() {
        return displayId;
    }

    public void setDisplayId(String displayId) {
        this.displayId = displayId;
    }

    public String getJudgeMode() {
        return judgeMode;
    }

    public void setJudgeMode(String judgeMode) {
        this.judgeMode = judgeMode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Integer getTimeLimit() {
        return timeLimit;
    }

    public void setTimeLimit(Integer timeLimit) {
        this.timeLimit = timeLimit;
    }

    public Integer getMemoryLimit() {
        return memoryLimit;
    }

    public void setMemoryLimit(Integer memoryLimit) {
        this.memoryLimit = memoryLimit;
    }

    public Integer getStackLimit() {
        return stackLimit;
    }

    public void setStackLimit(Integer stackLimit) {
        this.stackLimit = stackLimit;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getInput() {
        return input;
    }

    public void setInput(String input) {
        this.input = input;
    }

    public String getOutput() {
        return output;
    }

    public void setOutput(String output) {
        this.output = output;
    }

    public String getInputExamples() {
        return inputExamples;
    }

    public void setInputExamples(String inputExamples) {
        this.inputExamples = inputExamples;
    }

    public String getOutputExamples() {
        return outputExamples;
    }

    public void setOutputExamples(String outputExamples) {
        this.outputExamples = outputExamples;
    }

    public Integer getSource() {
        return source;
    }

    public void setSource(Integer source) {
        this.source = source;
    }

    public Integer getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Integer difficulty) {
        this.difficulty = difficulty;
    }

    public String getHint() {
        return hint;
    }

    public void setHint(String hint) {
        this.hint = hint;
    }

    public Integer getAuth() {
        return auth;
    }

    public void setAuth(Integer auth) {
        this.auth = auth;
    }

    public Integer getIoScore() {
        return ioScore;
    }

    public void setIoScore(Integer ioScore) {
        this.ioScore = ioScore;
    }

    public Byte getCodeShare() {
        return codeShare;
    }

    public void setCodeShare(Byte codeShare) {
        this.codeShare = codeShare;
    }

    public String getSpjCode() {
        return spjCode;
    }

    public void setSpjCode(String spjCode) {
        this.spjCode = spjCode;
    }

    public String getSpjLanguage() {
        return spjLanguage;
    }

    public void setSpjLanguage(String spjLanguage) {
        this.spjLanguage = spjLanguage;
    }

    public String getUserExtraFile() {
        return userExtraFile;
    }

    public void setUserExtraFile(String userExtraFile) {
        this.userExtraFile = userExtraFile;
    }

    public String getJudgeExtraFile() {
        return judgeExtraFile;
    }

    public void setJudgeExtraFile(String judgeExtraFile) {
        this.judgeExtraFile = judgeExtraFile;
    }

    public String getJudgeCaseMode() {
        return judgeCaseMode;
    }

    public void setJudgeCaseMode(String judgeCaseMode) {
        this.judgeCaseMode = judgeCaseMode;
    }

    public Byte getIsRemoveEndBlank() {
        return isRemoveEndBlank;
    }

    public void setIsRemoveEndBlank(Byte isRemoveEndBlank) {
        this.isRemoveEndBlank = isRemoveEndBlank;
    }

    public Byte getOpenCaseResult() {
        return openCaseResult;
    }

    public void setOpenCaseResult(Byte openCaseResult) {
        this.openCaseResult = openCaseResult;
    }

    public String getCaseVersion() {
        return caseVersion;
    }

    public void setCaseVersion(String caseVersion) {
        this.caseVersion = caseVersion;
    }

    public Byte getIsUploadCase() {
        return isUploadCase;
    }

    public void setIsUploadCase(Byte isUploadCase) {
        this.isUploadCase = isUploadCase;
    }

    public Integer getModifiedUser() {
        return modifiedUser;
    }

    public void setModifiedUser(Integer modifiedUser) {
        this.modifiedUser = modifiedUser;
    }

    public Boolean getIsGroup() {
        return isGroup;
    }

    public void setIsGroup(Boolean isGroup) {
        this.isGroup = isGroup;
    }

    public Long getGid() {
        return gid;
    }

    public void setGid(Long gid) {
        this.gid = gid;
    }

    public Integer getApplyPublicProgress() {
        return applyPublicProgress;
    }

    public void setApplyPublicProgress(Integer applyPublicProgress) {
        this.applyPublicProgress = applyPublicProgress;
    }

    public Boolean getIsFileIo() {
        return isFileIo;
    }

    public void setIsFileIo(Boolean isFileIo) {
        this.isFileIo = isFileIo;
    }

    public String getIoReadFileName() {
        return ioReadFileName;
    }

    public void setIoReadFileName(String ioReadFileName) {
        this.ioReadFileName = ioReadFileName;
    }

    public String getIoWriteFileName() {
        return ioWriteFileName;
    }

    public void setIoWriteFileName(String ioWriteFileName) {
        this.ioWriteFileName = ioWriteFileName;
    }

    public Integer getCreatedUser() {
        return createdUser;
    }

    public void setCreatedUser(Integer createdUser) {
        this.createdUser = createdUser;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}