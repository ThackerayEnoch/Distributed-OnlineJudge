package com.doj.domain;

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
public class LogDbMetrics {
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
    * 节点名称
    */
    private String nodeName;

    /**
    * 节点角色
    */
    private Integer role;

    /**
    * QPS
    */
    private Long queries;

    /**
    * 延迟
    */
    private Integer latency;

    /**
    * 是否同步
    */
    private Boolean inSync;

    private Date createTime;
}