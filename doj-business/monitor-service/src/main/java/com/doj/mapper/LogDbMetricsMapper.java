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

    @Select("SELECT VARIABLE_VALUE FROM performance_schema.global_status WHERE VARIABLE_NAME = 'Threads_connected'")
    Integer getConnectionCount();

    void deleteDatabaseMetrics();

    void updateIpWhitelistIsEnable();
}