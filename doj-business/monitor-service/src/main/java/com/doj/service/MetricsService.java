package com.doj.service;

import com.doj.domain.LogError;
import com.doj.pojo.vo.*;

import java.util.List;

/**
 * @author ThackerayEnoch
 * @since 2025/2/27 22:18
 */
public interface MetricsService {
    ServerInfoMetricsVO getMetrics();

    JudgeMonitorVO getJudgeMonitor();

    List<ErrorVO> getErrors();

    LogError getErrorInfo(Long id);

    JudgeTaskVO getJudgeTaskInfo();

    List<OperationLogVO> getOperationLogs();
}
