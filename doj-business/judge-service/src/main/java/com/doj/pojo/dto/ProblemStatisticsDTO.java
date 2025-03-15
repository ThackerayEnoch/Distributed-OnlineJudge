package com.doj.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/3/11 13:57
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProblemStatisticsDTO {
    private Long problemId;
    private Integer acCount;
    private Integer waCount;
    private Integer tleCount;
    private Integer mleCount;
    private Integer reCount;
    private Integer ceCount;
    private Integer submissionCount;
    private Integer otherCount;
}
