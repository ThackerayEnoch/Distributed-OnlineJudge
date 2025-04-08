package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author ThackerayEnoch
 * @since 2025/2/23 13:06
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminUserInfoVO {
    private Long id;
    private String nickname;
    private String username;
    private String lastLogin;
    private String signedUp;
    private String expireTime;
    private Boolean status;
}
