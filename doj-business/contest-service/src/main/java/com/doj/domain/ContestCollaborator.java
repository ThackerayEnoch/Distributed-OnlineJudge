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
public class ContestCollaborator {
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
    * 作业ID
    */
    private Long contestId;

    /**
    * 用户ID
    */
    private Long userId;

    private Date createTime;
}