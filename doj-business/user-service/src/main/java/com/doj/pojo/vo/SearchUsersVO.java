package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author ThackerayEnoch
 * @since 2025/8/2 13:28
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchUsersVO {
    private Long id;
    private String username;
    private String nickname;
}
