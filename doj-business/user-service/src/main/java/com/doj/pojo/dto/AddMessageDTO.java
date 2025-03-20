package com.doj.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/3/18 16:59
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddMessageDTO {
    @NotNull(message = "issueID不能为空")
    private Long id;
    @NotBlank(message = "消息不能为空")
    @Length(min=1,max=60000,message = "长度要介于1-60000")
    private String message;
}
