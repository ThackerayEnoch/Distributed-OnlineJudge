package com.doj.pojo.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/2/20 17:34
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminContestProblemBO {
    private Long id;
    private String title;
    private Integer displayId;
}
