package com.doj.pojo.vo;

import lombok.*;

import java.io.Serializable;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/15 19:33
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LanguageVO implements Serializable {
    private Long id;
    private String description;
    private String name;
    private String oj;
    private Boolean isSpj;
}
