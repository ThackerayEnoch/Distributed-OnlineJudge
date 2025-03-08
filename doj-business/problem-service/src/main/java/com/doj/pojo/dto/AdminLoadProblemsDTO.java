package com.doj.pojo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**

 * @author ThackerayEnoch
 * @since 2025/2/25 15:37
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdminLoadProblemsDTO {
    @NotNull(message = "分页偏移量不能为空")
    @Min(value = 0,message = "分页偏移量不能小于0")
    private Integer offset;
    @NotNull(message = "是否为自己不能为空")
    private Boolean own;
    @NotNull(message = "权限筛选不能为空")
    private Integer auth;
    private String content;
}
