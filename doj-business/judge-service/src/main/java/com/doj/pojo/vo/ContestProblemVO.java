package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author ThackerayEnoch
 * @since 2025/3/24 15:10
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ContestProblemVO {
    private Long id;
    private Integer displayId;
    private String title;
}
