package com.doj.pojo.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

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
public class ProblemStatBO implements Serializable {
    private Integer totalSubmission;
    private Integer solvedCount;
    private Boolean isSolved;
    private Integer score;
}
