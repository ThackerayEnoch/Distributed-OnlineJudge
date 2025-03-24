package com.doj.pojo.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import java.util.Date;
import java.util.List;

/**
 * @author ThackerayEnoch
 * @since 2025/3/23 14:10
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdminCreateGroupDTO {
    private Long id;

    @NotBlank(message = "名称是必填项")
    @Length(max = 32, message = "名称最多为32个字符")
    private String name;

    @Length(max = 64, message = "描述最多为64个字符")
    private String description;

    @NotNull(message = "权限是必填项")
    @Min(value = 0, message = "权限至少为0")
    @Max(value = 2, message = "权限最多为2")
    private Integer auth;

    @NotNull(message = "开始时间是必填项")
    @Min(value = 0, message = "开始时间至少为0")
    private Long startTime;

    @NotNull(message = "结束时间是必填项")
    @Min(value = 0, message = "结束时间至少为0")
    private Long endTime;

    @Length(max = 32, message = "密码最多为32个字符")
    private String password;

    @NotEmpty(message = "学生名单不能为空")
    private List<@NotBlank(message = "学生姓名不能为空") String> studentNames;
}
