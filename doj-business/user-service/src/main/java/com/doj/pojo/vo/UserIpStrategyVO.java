package com.doj.pojo.vo;

import com.doj.enums.IpMode;
import com.doj.enums.IpScope;
import com.doj.model.IpWhitelistEntry;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author ThackerayEnoch
 * @since 2025/8/1 18:07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserIpStrategyVO  implements Serializable {
    private Long userId;
    private Long createdUserId;
    private String createdUsername;
    private String username;
    private String nickname;
    private Boolean isEnabled;
    private IpMode ipv4Mode;
    private IpMode ipv6Mode;
    private IpScope ipScope;
    private Date updateTime;
    private Date expireTime;
    private String remark;
    private List<IpWhitelistEntry> whitelist;
}
