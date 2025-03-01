package com.doj.controller;

import com.doj.domain.LogError;
import com.doj.pojo.vo.ErrorVO;
import com.doj.pojo.vo.JudgeMonitorVO;
import com.doj.pojo.vo.ServerInfoMetricsVO;
import com.doj.service.MetricsService;
import lombok.RequiredArgsConstructor;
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
    /**
     * 获取错误信息列表
     * @author ThackerayEnoch
     * @since 2025/3/1 14:53
     **/
    @GetMapping("/dashboard/errors")
    public List<ErrorVO> getErrors(){
        return metricsService.getErrors();
    }
    /**
     * 获取错误信息详情
     * @author ThackerayEnoch
     * @since 2025/3/1 14:54
     **/
    @GetMapping("/dashboard/error")
    public LogError getErrorInfo(@RequestParam("id") Long id){
        return metricsService.getErrorInfo(id);
    }
}
