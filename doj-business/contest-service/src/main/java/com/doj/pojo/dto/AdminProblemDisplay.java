package com.doj.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author ThackerayEnoch
 * @since 2025/3/15 19:54
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminProblemDisplay {
    private Long problemId;
    private String title;
    private Integer displayId;
}
