package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author ThackerayEnoch
 * @since 2025/2/27 22:14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceVO {
    private String name;
    private String ip;
    private Integer port;
    private String uptime;
    private Integer cpu;
    private Integer mem;
    private Boolean status;
}
