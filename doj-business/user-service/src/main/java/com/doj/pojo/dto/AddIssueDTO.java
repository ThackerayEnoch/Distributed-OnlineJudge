package com.doj.pojo.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import java.util.List;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/3/18 14:59
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddIssueDTO {
    @NotBlank(message = "标题不能为空")
    @Length(max = 60, message = "标题长度不能超过60个字符")
    private String title;
    @Length(max = 60000, message = "标题长度不能超过60000个字符")
    private String content;
    @NotEmpty(message = "标签不能为空")
    private List<Integer> labels;
    @NotNull(message = "优先级不能为空")
    @Min(value = 0, message = "优先级最小值为0")
    @Max(value = 2, message = "优先级最大值为2")
    private Integer priority;
}
