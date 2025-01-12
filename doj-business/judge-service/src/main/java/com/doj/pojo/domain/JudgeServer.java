package com.doj.pojo.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class JudgeServer implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer id;
    /**
    * 判题机名字
    */
    private String name;
    /**
    * 判题机IP
    */
    private String ip;
    /**
    * 判题机端口
    */
    private Integer port;
    /**
    * ip:port
    */
    private String url;
    /**
    * 判题机所在服务器cpu核心数
    */
    private Integer cpuCore;
    /**
    * 当前判题数
    */
    private Integer taskNumber;
    /**
    * 判题并发最大数
    */
    private Integer maxTaskNumber;
    /**
    * 0可以，1不可用
    */
    private Integer status;
    /**
    * 版本控制
    */
    private Integer version;
    /**
    * 是否为远程判题vj
    */
    private Byte isRemote;
    /**
    * 当前机器是否可提交cf，控制机器一次只能一账号交题
    */
    private Byte cfSubmittable;
    /**
    * 创建时间
    */
    private Date createTime;
    /**
    * 更新时间
    */
    private Date updateTime;
}