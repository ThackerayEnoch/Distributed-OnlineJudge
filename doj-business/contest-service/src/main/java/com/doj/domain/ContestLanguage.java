package com.doj.domain;

import java.io.Serial;
import java.io.Serializable;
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
public class ContestLanguage  implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    /**
    * 记录id
    */
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long contestId;

    private Long languageId;

    private Date createTime;

    private Date updateTime;
}