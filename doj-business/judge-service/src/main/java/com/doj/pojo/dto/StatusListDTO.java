package com.doj.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/3/3 20:41
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatusListDTO {
    private Integer currentPage;
    private Long problemId;
    private Long contestId;
    private Long userId;
    private String type;
    private String status;
}
