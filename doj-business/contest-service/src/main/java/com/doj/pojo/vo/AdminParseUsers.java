package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/2/14 22:08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminParseUsers {
    private Long id;
    private String studentId;
    private String nickname;
}
