package com.doj.pojo.vo.Statistics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author ThackerayEnoch
 * @since 2025/2/19 16:31
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProblemVO implements Serializable {
    private Long id;
    private Integer displayId;
    private String title;
    private Integer submissions;
    private Integer passRate;
}
