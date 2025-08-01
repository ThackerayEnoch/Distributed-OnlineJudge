package com.doj.pojo.dto;

import com.doj.enums.IpMode;
import com.doj.enums.IpScope;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import java.util.List;

/**
 * @author ThackerayEnoch
 * @since 2025/8/1 20:22
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserWhitelistDTO {
    @NotNull
    @Min(0)
    private Long id;
    @NotNull
    private IpMode ipv4Mode;
    @NotNull
    private IpMode ipv6Mode;
    @NotNull
    private IpScope ipScope;
    private List<String> ipv4;
    private List<String> ipv6;
    @Length(max = 255)
    private String remark;
    @Min(0)
    private Long expireTime;
}
