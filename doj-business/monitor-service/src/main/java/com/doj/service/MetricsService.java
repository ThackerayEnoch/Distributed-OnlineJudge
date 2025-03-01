package com.doj.service;

import com.doj.pojo.vo.JudgeMonitorVO;
import com.doj.pojo.vo.ServerInfoMetricsVO;

/**
 * @author ThackerayEnoch
 * @since 2025/2/27 22:18
 */
public interface MetricsService {
    ServerInfoMetricsVO getMetrics();

    JudgeMonitorVO getJudgeMonitor();
}
