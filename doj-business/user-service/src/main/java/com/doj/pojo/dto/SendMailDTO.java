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
 * @since 2025/8/24 14:29
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SendMailDTO {
    private Long parentId;
    @NotNull
    private Long authorId;
    @NotNull
    private Long receiver;
   @NotBlank
    private String subject;
    @NotBlank
    private String content;
}
