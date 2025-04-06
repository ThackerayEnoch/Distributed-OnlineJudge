package com.doj.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/4/4 15:50
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminCreateAndUpdateTagDTO {
    private Long id;
    @NotBlank(message = "标签名不能为空")
    @Length(max = 12, message = "标签名长度不能超过12个字符")
    private String name;
    @NotBlank(message = "标签颜色不能为空")
    @Length(max = 7, message = "标签颜色长度不能超过7个字符")
    private String color;
}
