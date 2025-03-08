package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/2/17 17:00
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdminProblemVO {
    private Long id;
    private String title;
    private Integer difficulty;
    private Integer number;
    private String createTime;
    private String updateTime;
}
