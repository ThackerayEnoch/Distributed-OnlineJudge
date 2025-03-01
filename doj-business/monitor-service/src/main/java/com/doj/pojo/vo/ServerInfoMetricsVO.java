package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author ThackerayEnoch
 * @since 2025/2/27 22:06
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServerInfoMetricsVO {
    private Integer masterLoad;
    private Long qps;
    private Integer healthyNodes;
    private Integer copyDelay;
    List<DbNode> dbNodes;
    List<ServiceVO> serviceVOS;
}
