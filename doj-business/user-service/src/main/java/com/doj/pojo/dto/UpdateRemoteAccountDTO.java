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
 * @since 2025/8/20 13:47
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateRemoteAccountDTO {
    @NotNull(message = "ID不能为空")
    private Long id;
    @NotBlank(message = "用户名不能为空")
    private String username;
    private String password;
    @NotNull(message = "状态不能为空")
    private Boolean isValid;
    @NotNull(message = "私有状态不能为空")
    private Boolean isPrivate;
}
