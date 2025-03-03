package com.doj.pojo.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/3/2 23:13
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProblemStatBO {
    private Integer totalSubmission;
    private Integer solvedCount;
    private Boolean isSolved;
    private Integer score;
}
