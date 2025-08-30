package com.doj.config;

import com.alibaba.druid.pool.DruidDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.sql.SQLException;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/30 22:30
 */
@Configuration
public class DruidConfig {
    // 从配置文件中读取数据库连接信息
    @Value("${spring.datasource.url}")
    private String url;

    @Value("${spring.datasource.username}")
    private String username;

    @Value("${spring.datasource.password}")
    private String password;

    @Value("${spring.datasource.driver-class-name}")
    private String driverClassName;

    @Bean
    public DataSource dataSource() throws SQLException {
        DruidDataSource dataSource = new DruidDataSource();

        // 数据库连接相关配置
        dataSource.setUrl(url);
        dataSource.setUsername(username);
        dataSource.setPassword(password);
        dataSource.setDriverClassName(driverClassName);

        // 连接池配置
        // 初始化连接数
        dataSource.setInitialSize(32);
        // 最小空闲连接数
        dataSource.setMinIdle(16);
        // 最大连接数
        dataSource.setMaxActive(200);
        // 获取连接最大等待时间（毫秒）
        dataSource.setMaxWait(60000);

        // 空闲连接检测配置
        // 检测空闲连接的间隔时间
        dataSource.setTimeBetweenEvictionRunsMillis(60000);
        // 最小空闲连接时间
        dataSource.setMinEvictableIdleTimeMillis(300000);

        // 连接有效性检测配置
        dataSource.setValidationQuery("SELECT 1");
        dataSource.setTestWhileIdle(true);
        dataSource.setTestOnBorrow(false);
        dataSource.setTestOnReturn(false);

        // PreparedStatement 缓存
        dataSource.setPoolPreparedStatements(true);
        dataSource.setMaxPoolPreparedStatementPerConnectionSize(20);

        return dataSource;
    }
}
