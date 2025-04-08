package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/4/4 15:47
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TagVO implements Serializable {
    private Long id;
    private String name;
    private String color;
}
