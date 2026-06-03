package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author ThackerayEnoch
 * @since  2026/6/3 22:51
 */
@Data
@Builder
@AllArgsConstructor
public class AdminTokenListVO {
    private List<AdminTokenVO> list;
    private Integer total;
}
