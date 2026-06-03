package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * @author ThackerayEnoch
 * @since  2026/6/3 22:45
 */
@Data
@Builder
@AllArgsConstructor
public class AdminTokenVO {
    private Long uid;
    private String username;
    private String nickname;
    private Integer roleId;
    private String loginTime;
    private String loingIp;
    private Integer tokenTtlSeconds;
}
