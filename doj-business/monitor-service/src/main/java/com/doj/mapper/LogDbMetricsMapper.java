package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;
import com.doj.domain.LogDbMetrics;

/**
 * @author ThackerayEnoch
 */
public interface LogDbMetricsMapper extends BaseMapper<LogDbMetrics> {
    void logDatabaseMetrics();

    @Select("SELECT 1")
    int pingDatabase();

    @Select("SHOW GLOBAL STATUS LIKE 'Threads_connected';")
    Integer getConnectionCount();

    void deleteDatabaseMetrics();

    void updateIpWhitelistIsEnable();
}