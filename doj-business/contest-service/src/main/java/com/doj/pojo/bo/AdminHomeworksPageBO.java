package com.doj.pojo.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/2/13 20:31
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdminHomeworksPageBO {
    private Long id;
    private String nickname;
    private String title;
    private Integer auth;
    private Integer type;
    private Integer visible;
    private String startTime;
    private String endTime;
}
