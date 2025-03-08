package com.doj.pojo.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/2/20 16:55
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminContestUserInfoBO {
    private Long id;
    private String nickname;
}
