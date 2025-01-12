package com.doj.common.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;
/**
 * @author ThackerayEnoch
 */
@Data

@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class JudgeServer implements Serializable {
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
    private Boolean isRemote;

    /**
    * 当前机器是否可提交cf，控制机器一次只能一账号交题
    */
    private Boolean cfSubmittable;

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