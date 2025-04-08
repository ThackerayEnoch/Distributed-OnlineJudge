package com.doj.domain;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("`group`")
public class Group  implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    /**
    * 记录id
    */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
    * 班级名
    */
    private String name;

    /**
    * 班级描述
    */
    private String description;

    /**
    * 创建人id
    */
    private Long creator;

    /**
    * 是否启用
    */
    private Byte status;

    /**
    * 失效时间，即到时间班级转化为禁用表示课程已结束的班级
    */
    private Date startTime;
    private Date endTime;

    /**
    * 创建时间
    */
    private Date createTime;

    /**
    * 更新时间
    */
    private Date updateTime;
}