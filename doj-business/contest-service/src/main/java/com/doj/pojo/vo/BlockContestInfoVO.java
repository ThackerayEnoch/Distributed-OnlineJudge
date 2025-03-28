package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/3/26 13:37
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlockContestInfoVO {
    private String title;
    private Integer auth;
}
