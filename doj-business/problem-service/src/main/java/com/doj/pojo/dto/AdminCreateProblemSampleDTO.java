package com.doj.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author ThackerayEnoch
 * @since 2025/2/9 14:51
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminCreateProblemSampleDTO {
    private Integer id;
    private String input;
    private String output;
    private Integer score;
    private Integer subtask;
    private Boolean collapsed;
}
