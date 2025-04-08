package com.doj.pojo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/4/8 14:14
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserExpireTimeDTO {
    @NotNull(message = "用户ID不能为空")
    private Long id;
    @NotNull(message = "过期时间不能为空")
    @Min(value = 0, message = "过期时间不能小于0")
    private Long expireTime;
}
