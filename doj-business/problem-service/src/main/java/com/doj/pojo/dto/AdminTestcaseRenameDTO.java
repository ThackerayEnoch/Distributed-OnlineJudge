package com.doj.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/2/25 16:23
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminTestcaseRenameDTO {
    @NotNull(message = "测试点id不能为空")
    private Long id;
    @NotBlank(message = "测试点名称不能为空")
    private String name;
}
