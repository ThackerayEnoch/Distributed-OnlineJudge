package com.doj.pojo.bo;

import cn.hutool.core.date.DateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/2/20 17:16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminContestProblemStatusBO {
    private Long id;
    private Long userId;
    private Long problemId;
    private Date submitTime;
    private Integer status;
    private Integer recordStatus;
}
