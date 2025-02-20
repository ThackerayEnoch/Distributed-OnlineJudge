package com.doj.pojo.vo.Statistics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author ThackerayEnoch
 * @since 2025/2/19 16:31
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopRateVO {
    private Integer submitRate;
    private Integer passRate;
    private Integer avgRate;
    private String difficultTitle;
}
