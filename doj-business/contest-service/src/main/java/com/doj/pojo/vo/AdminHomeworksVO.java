package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author ThackerayEnoch
 * @since 2025/2/13 19:59
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminHomeworksVO {
    private Long id;
    private String title;
    private Integer auth;
    private Integer type;
    private Integer visible;
    private String startTime;
    private String endTime;
    private String creator;
}
