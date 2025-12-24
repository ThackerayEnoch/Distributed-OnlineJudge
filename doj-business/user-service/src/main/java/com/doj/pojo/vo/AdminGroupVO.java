package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @author ThackerayEnoch
 * @since 2025/3/23 13:45
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminGroupVO  implements Serializable {
    private Long id;
    private String name;
    private String description;
    private Integer userCount;
    private Integer auth;
    private Date startTime;
    private Date endTime;
    private Boolean isOwner;
    private String creatorName;
    private Boolean isEnded;
}
