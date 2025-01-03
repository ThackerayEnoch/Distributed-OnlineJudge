package com.doj.domain;

import java.io.Serializable;
import java.util.Date;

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
    private byte[] share;
    /**
    * 编译错误或提醒
    */
    private byte[] errorMessage;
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

    public Long getSubmitId() {
        return submitId;
    }

    public void setSubmitId(Long submitId) {
        this.submitId = submitId;
    }

    public String getDisplayPid() {
        return displayPid;
    }

    public void setDisplayPid(String displayPid) {
        this.displayPid = displayPid;
    }

    public Long getpId() {
        return pId;
    }

    public void setpId(Long pId) {
        this.pId = pId;
    }

    public Long getuId() {
        return uId;
    }

    public void setuId(Long uId) {
        this.uId = uId;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public byte[] getShare() {
        return share;
    }

    public void setShare(byte[] share) {
        this.share = share;
    }

    public byte[] getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(byte[] errorMessage) {
        this.errorMessage = errorMessage;
    }

    public Integer getTime() {
        return time;
    }

    public void setTime(Integer time) {
        this.time = time;
    }

    public Integer getMemory() {
        return memory;
    }

    public void setMemory(Integer memory) {
        this.memory = memory;
    }

    public Integer getLength() {
        return length;
    }

    public void setLength(Integer length) {
        this.length = length;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public Integer getCpid() {
        return cpid;
    }

    public void setCpid(Integer cpid) {
        this.cpid = cpid;
    }

    public String getJudger() {
        return judger;
    }

    public void setJudger(String judger) {
        this.judger = judger;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public Integer getCid() {
        return cid;
    }

    public void setCid(Integer cid) {
        this.cid = cid;
    }

    public Integer getOiRankScore() {
        return oiRankScore;
    }

    public void setOiRankScore(Integer oiRankScore) {
        this.oiRankScore = oiRankScore;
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