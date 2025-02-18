package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author ThackerayEnoch
 * @since 2025/2/17 16:55
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminAllProblemVO {
    private Long id;
    private String title;
    private Integer difficulty;
    private Long total;
    private Long solved;
}
