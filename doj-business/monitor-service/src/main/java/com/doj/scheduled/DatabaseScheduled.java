package com.doj.scheduled;

import com.doj.mapper.LogDbMetricsMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * @author ThackerayEnoch
 * @since 2025/2/27 20:59
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DatabaseScheduled {
    private final LogDbMetricsMapper logDbMetricsMapper;

    @Scheduled(fixedRate = 2000)
    public void collectDatabaseMetrics() {
        logDbMetricsMapper.logDatabaseMetrics();
    }

    @Scheduled(cron = "0 0 0/1 * * ?")
    public void deleteDatabaseMetrics() {
        logDbMetricsMapper.deleteDatabaseMetrics();
    }

    @Scheduled(cron = "0 0 0 * * ?")
    public void updateIpWhitelistIsEnable() {
        logDbMetricsMapper.updateIpWhitelistIsEnable();
    }
}
