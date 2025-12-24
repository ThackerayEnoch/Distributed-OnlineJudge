package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author ThackerayEnoch
 * @since 2025/8/2 13:28
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchUsersVO implements Serializable {
    private Long id;
    private String username;
    private String nickname;
}
