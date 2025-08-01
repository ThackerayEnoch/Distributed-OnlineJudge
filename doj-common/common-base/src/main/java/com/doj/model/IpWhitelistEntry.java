package com.doj.model;

import com.doj.enums.IpType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author ThackerayEnoch
 * @since 2025/8/1 17:20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IpWhitelistEntry {
    private String ipCidr;
    private IpType ipType;
}
