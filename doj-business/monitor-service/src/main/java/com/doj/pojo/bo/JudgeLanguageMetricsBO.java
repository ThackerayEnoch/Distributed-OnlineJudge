package com.doj.pojo.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/3/1 12:42
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JudgeLanguageMetricsBO {
    private Integer total;
    private Integer ac;
    private Integer c;
    private Integer cpp;
    private Integer java;
    private Integer python;
    private Integer other;
}
