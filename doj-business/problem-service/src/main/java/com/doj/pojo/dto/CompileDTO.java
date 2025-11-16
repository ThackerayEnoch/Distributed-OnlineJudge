package com.doj.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import java.io.Serializable;

/**
 * 编译代码传输对象
 * @author ThackerayEnoch
 * @since  2025/11/16 17:45
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompileDTO implements Serializable {
    @NotBlank(message = "代码不能为空")
    @Length(min = 1, max = 65535, message = "代码长度应在1~65535之间")
    private String code;
    @NotBlank(message = "类型不能为空")
    @Length(min = 1, max = 100, message = "类型长度应在1~100之间")
    private String type;
    private Long pid;
}
