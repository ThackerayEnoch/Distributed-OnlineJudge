package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author ThackerayEnoch
 * @since 2026/5/26 11:06
 */
@Data
@Builder
@AllArgsConstructor
public class AdminLoginLogResultVO {
    private List<AdminLoginLogVO> list;
    private Long nextCursor;
    private Boolean hasMore;
    private Long total;
}
