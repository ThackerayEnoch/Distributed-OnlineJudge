package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/3/23 14:24
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdminGroupInfoVO implements Serializable {
    private Long id;
    private String name;
    private String description;
    private Integer auth;
    private Integer status;
    private Long creator;
    private String creatorName;
    private String password;
    private Date startTime;
    private Date endTime;
    private Date createTime;
    private Integer studentCount;
    private List<String> students;
}
