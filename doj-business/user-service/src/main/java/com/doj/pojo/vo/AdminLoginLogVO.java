package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * @author ThackerayEnoch
 * @since 2026/5/26 11:06
 */
@Data
@Builder
@AllArgsConstructor
public class AdminLoginLogVO {
    private Long id;
    private Long userId;
    private String username;
    private String loginTime;
    private String loginIp;
    private String ipRegion;
    private Boolean success;
    private String reason;
    private String device;
}
