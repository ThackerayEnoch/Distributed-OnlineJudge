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
public class ProblemLanguage {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long pid;

    private Long lid;

    private Date createTime;

    private Date updateTime;
}