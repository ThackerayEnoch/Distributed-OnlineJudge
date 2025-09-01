package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/3/1 14:47
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorVO {
    private Long id;
    private String date;
    private String errorLevel;
    private String errorMessage;
}
