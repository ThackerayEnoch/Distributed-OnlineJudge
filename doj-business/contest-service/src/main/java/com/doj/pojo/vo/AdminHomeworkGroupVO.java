package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author ThackerayEnoch
 * @since 2025/2/15 11:56
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminHomeworkGroupVO {
    private Long id;
    private String name;
    private String creator;
}
