package com.doj.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/2/18 21:38
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminUpdateContestProblemEntityDTO {
    private Long id;
    private Integer number;
}
