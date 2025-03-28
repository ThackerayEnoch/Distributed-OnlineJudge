package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/3/24 15:09
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ContestVO {
    private Long id;
    private String title;
}
