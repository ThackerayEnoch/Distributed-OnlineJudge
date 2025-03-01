package com.doj.controller;

import com.doj.pojo.vo.JudgeMonitorVO;
import com.doj.pojo.vo.ServerInfoMetricsVO;
import com.doj.service.MetricsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author ThackerayEnoch
 * @since 2025/2/27 21:50
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class MetricsController {
    private final MetricsService metricsService;
    /**
     * 获取数据库、微服务、服务器状态指标
     * @author ThackerayEnoch
     * @since 2025/2/27 21:52
     **/
    @GetMapping("/dashboard/metrics/server")
    public ServerInfoMetricsVO getMetrics() {
       return metricsService.getMetrics();
    }
    /**
     * 获取提交统计信息
     * @author ThackerayEnoch
     * @since 2025/3/1 13:08
     **/
    @GetMapping("/dashboard/metrics/judge")
    public JudgeMonitorVO getJudgeMonitor() {
        return metricsService.getJudgeMonitor();
    }
}
