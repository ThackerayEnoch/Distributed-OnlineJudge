package com.doj.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

/**
 * @author ThackerayEnoch
 * @since 2025/3/29 14:40
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddUpdateNoticeDTO {
    private Long id;
    @NotBlank(message = "标题不能为空")
    @Length(min = 6, max = 30, message = "标题应在6-30长度")
    private String title;
    @NotBlank(message = "内容不能为空")
    @Length(min = 1, max = 65565, message = "内容应在1-65565长度")
    private String content;
}
