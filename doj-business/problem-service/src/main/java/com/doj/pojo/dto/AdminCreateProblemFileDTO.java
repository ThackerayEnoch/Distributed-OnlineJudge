package com.doj.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author ThackerayEnoch
 * @since 2025/2/9 14:52
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminCreateProblemFileDTO {
    private String name;
    private String code;
}
