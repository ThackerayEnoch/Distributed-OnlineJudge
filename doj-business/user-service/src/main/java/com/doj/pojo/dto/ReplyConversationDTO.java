package com.doj.pojo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

/**
 * @author ThackerayEnoch
 * @since  2025/12/23 14:09
 */
@Data
public class ReplyConversationDTO {
    @NotNull(message = "竞赛ID不能为空")
    @Min(value = 1000, message = "竞赛ID格式错误")
    Long contestId;
    @NotNull(message = "主聊天ID不能为空")
    @Min(value = 0, message = "主聊天ID格式错误")
    Long conversationId;
    @NotBlank(message = "回复内容不能为空")
    @Length(max = 1000, message = "回复内容长度不能超过1000个字符")
    String content;
}
