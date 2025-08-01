package com.doj.model;

import com.doj.enums.IpMode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author ThackerayEnoch
 * @since 2025/8/1 17:18
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserIpStrategy {
    private Long userId;
    private String nickname;
    private IpMode ipv4Mode;
    private IpMode ipv6Mode;
    private List<IpWhitelistEntry> whitelist;
}
