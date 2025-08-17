package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author ThackerayEnoch
 * @since 2025/3/2 22:26
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProblemStatVO implements Serializable {
    private Integer totalSubmission;
    private Integer solvedCount;
    private Integer userScore;
    private Boolean isSolved;
}
