package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author ThackerayEnoch
 * @since 2025/2/27 22:10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DbNode {
    private String name;
    private Integer role;
    private Long latency;
    private Integer connection;
    private Boolean inSync;
}
