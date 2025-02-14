package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/2/11 13:35
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminTestCaseInfoVO {
    private Long id;
    private String input;
    private String output;
    private Integer score;
    private Integer subtask;
}
