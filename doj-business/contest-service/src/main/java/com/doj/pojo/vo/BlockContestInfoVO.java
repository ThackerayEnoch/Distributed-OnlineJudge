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
 * @since 2025/3/26 13:37
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlockContestInfoVO implements Serializable {
    private String title;
    private Boolean hasPassword;
    private Integer auth;
}
