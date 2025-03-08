package com.doj.pojo.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/2/16 22:39
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ContestUserInfoBO {
    private Long id;
    private String username;
}
