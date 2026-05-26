package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * @description:
 * @author: ThackerayEnoch
 * @time: 2026/5/26 13:05
 */
@Data
@Builder
@AllArgsConstructor
public class AdminLoginLogsStatVO {
    private Long success;
    private Long failure;
}
