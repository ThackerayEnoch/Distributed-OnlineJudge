package com.doj.controller;

import com.doj.domain.LogError;
import com.doj.pojo.vo.*;
import com.doj.service.MetricsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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
    @PreAuthorize("hasAuthority('metrics:view')")
    public ServerInfoMetricsVO getMetrics() {
       return metricsService.getMetrics();
    }
    /**
     * 获取提交统计信息
     * @author ThackerayEnoch
     * @since 2025/3/1 13:08
     **/
    @GetMapping("/dashboard/metrics/judge")
    @PreAuthorize("hasAuthority('metrics:view')")
    public JudgeMonitorVO getJudgeMonitor() {
        return metricsService.getJudgeMonitor();
    }
    /**
     * 获取错误信息列表
     * @author ThackerayEnoch
     * @since 2025/3/1 14:53
     **/
    @GetMapping("/dashboard/errors")
    @PreAuthorize("hasAuthority('metrics:view')")
    public List<ErrorVO> getErrors(){
        return metricsService.getErrors();
    }
    /**
     * 获取错误信息详情
     * @author ThackerayEnoch
     * @since 2025/3/1 14:54
     **/
    @GetMapping("/dashboard/error")
    @PreAuthorize("hasAuthority('metrics:view')")
    public LogError getErrorInfo(@RequestParam("id") Long id){
        return metricsService.getErrorInfo(id);
    }
    /**
     * 获取判题队列信息
     * @author ThackerayEnoch
     * @since 2025/3/24 14:21
     **/
    @GetMapping("/dashboard/judgeTask")
    @PreAuthorize("hasAuthority('metrics:view')")
    public JudgeTaskVO getJudgeTaskInfo(){
        return metricsService.getJudgeTaskInfo();
    }
    /**
     * 获取操作日志
     * @author ThackerayEnoch
     * @since 2025/9/1 09:05
     **/
    @GetMapping("/dashboard/operation-log")
    @PreAuthorize("hasAuthority('metrics:view')")
    public List<OperationLogVO> getOperationLogs(){
        return metricsService.getOperationLogs();
    }
}
