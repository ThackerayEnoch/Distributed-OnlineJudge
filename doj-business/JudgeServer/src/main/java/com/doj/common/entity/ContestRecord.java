package com.doj.common.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ContestRecord implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer id;
    /**
    * 比赛id
    */
    private Integer cid;
    /**
    * 用户id
    */
    private Integer uid;
    /**
    * 题目id
    */
    private Integer pid;
    /**
    * 比赛中题目id
    */
    private Integer cpid;
    /**
    * 提交id，用于可重判
    */
    private Integer submitId;
    /**
    * 比赛展示的id
    */
    private String displayId;
    /**
    * 用户昵称
    */
    private String nickname;
    /**
    * 提交结果，0表示未AC通过不罚时，1表示AC通过，-1为未AC通过算罚时
    */
    private Integer status;
    /**
    * 具体提交时间
    */
    private Date submitTime;
    /**
    * 提交时间，为提交时间减去比赛时间，时间戳
    */
    private Integer time;
    /**
    * OI比赛得分
    */
    private Integer score;
    /**
    * 提交的程序运行耗时
    */
    private Integer useTime;
    /**
    * AC是否已校验
    */
    private Byte checked;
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