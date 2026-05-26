package com.doj.pojo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author ThackerayEnoch
 * @since 2026/5/26 11:20
 */
@Data
@AllArgsConstructor
public class LoginLogQueryDTO {
    @NotNull(message = "分页大小不能为空")
    @Min(value = 10, message = "分页大小必须至少为10")
    @Max(value = 50, message = "分页大小不能超过50")
    private Long size;
    @Min(value = 0, message = "分页游标必须大于或等于0")
    private Long cursor;
    private String searchContent;
    @Min(-1)
    @Max(1)
    private Integer status;
}
