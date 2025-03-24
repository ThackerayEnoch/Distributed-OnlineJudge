package com.doj.pojo.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author ThackerayEnoch
 * @since 2025/3/23 13:45
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminGroupBO {
    private Long id;
    private String name;
    private String description;
    private Integer auth;
    private Integer userCount;
    private Date startTime;
    private Date endTime;
    private Long creator;
    private String creatorName;
}
