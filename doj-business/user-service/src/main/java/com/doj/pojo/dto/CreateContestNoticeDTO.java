package com.doj.pojo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

/**
 * @description:
 * @author: ThackerayEnoch
 * @time: 2025/12/22 20:57
 */
@Data
public class CreateContestNoticeDTO {
    @NotNull(message = "比赛ID不能为空")
    @Min(value = 1000, message = "比赛ID必须大于等于1000")
    private Long contestId;
    @NotBlank(message = "公告标题不能为空")
    @Length(max = 100, message = "公告标题长度不能超过100个字符")
    private String title;
    @NotBlank(message = "公告内容不能为空")
    @Length(max = 4096,message = "公告内容长度不能超过4096个字符")
    private String content;
}
