package com.doj.pojo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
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
 * @since 2025/2/15 12:15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateContestDTO {
    private Long id;
    @NotBlank(message = "作业标题不能为空")
    private String title;
    private String description;
    @NotNull(message = "作业权限不能为空")
    private Integer auth;
    @NotNull(message = "作业类型不能为空")
    private Integer type;
    private String password;
    @NotNull(message = "必须选择作业可见性")
    private Boolean visible;
    @NotNull(message = "必须选择是否开启查重")
    private Boolean duplicateCheck;
    @NotNull(message = "必须选择是否在排行榜中隐藏管理员用户")
    private Boolean isHideAdminUser;
    @NotEmpty(message = "必须选择至少一种编程语言")
    private List<Long> languages;
    @NotEmpty(message = "必须选择至少一个题目")
    private List<AdminProblemDisplay> problems;
    private List<Long> groupIds;
    private List<Long> collaborators;
    private List<String> users;
    @NotNull(message = "作业开始时间不能为空")
    private Long startTime;
    @NotNull(message = "作业结束时间不能为空")
    private Long endTime;
}
