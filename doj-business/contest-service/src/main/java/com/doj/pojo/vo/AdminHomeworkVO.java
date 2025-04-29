package com.doj.pojo.vo;

import com.doj.pojo.dto.AdminProblemDisplay;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/2/16 20:24
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminHomeworkVO {
    private Long id;
    private String title;
    private String description;
    private Integer auth;
    private Integer type;
    private String password;
    private Boolean visible;
    private Boolean duplicateCheck;
    private List<Long> groupIds;
    List<AdminHomeworkGroupVO> groups;
    private Long startTime;
    private Long endTime;
    private List<Long> languages;
    private List<AdminProblemDisplay> problems;
    private List<String> users;
    private List<Long> collaboratorIds;
    private List<AdminParseUsers> collaborators;
    private String createTime;
    private String updateTime;
}
