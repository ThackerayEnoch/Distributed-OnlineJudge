package com.doj.domain;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IssueTimeline {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long issueId;

    /**
    * 创建人
    */
    private Long userId;

    private String name;

    private Date createTime;
}