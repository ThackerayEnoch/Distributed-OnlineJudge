package com.doj.domain;

import java.io.Serializable;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author ThackerayEnoch
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MailMessage implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 顶级父消息
     */
    private Long parentId;

    /**
     * 发送人 0表示系统
     */
    private Long userId;

    /**
     * 接收人
     */
    private Long receiver;

    /**
     * 主题
     */
    private String subject;

    /**
     * 内容
     */
    private String content;

    /**
     * 类型
     */
    private Object type;

    /**
     * 状态
     */
    private Object status;

    /**
     * 优先级，递增
     */
    private Integer priority;

    /**
     * 是否已读
     */
    private Boolean isRead;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}