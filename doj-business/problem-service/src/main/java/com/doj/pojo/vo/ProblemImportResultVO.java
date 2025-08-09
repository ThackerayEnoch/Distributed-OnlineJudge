package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/9 20:02
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProblemImportResultVO {
    private String title;
    private Boolean result;
    private String message;
}
