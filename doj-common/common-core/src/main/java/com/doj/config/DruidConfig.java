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

        // --- 连接池大小配置 ---
        dataSource.setInitialSize(32);
        dataSource.setMinIdle(16);
        dataSource.setMaxActive(200);
        dataSource.setMaxWait(60000);

        // --- 核心修复：空闲连接检测配置 ---

        // 1. 检测频率：建议比原本的 60s 稍微快一点，比如 30s
        dataSource.setTimeBetweenEvictionRunsMillis(30000);

        // 2. 重点修改：最小空闲时间。
        // 既然 DB 是 600s 断开，这里设为 300s (5分钟) 比较稳健
        dataSource.setMinEvictableIdleTimeMillis(300000);

        // 3. 补充修改：最大空闲时间。
        // 强制连接在池中存活不得超过 9 分钟（540s），确保在 DB 600s 强杀前自杀
        dataSource.setMaxEvictableIdleTimeMillis(540000);

        // --- 连接有效性检测配置 ---
        dataSource.setValidationQuery("SELECT 1");
        // 必须保持 true。当连接空闲时，Druid 会根据上面的检测间隔(30s)去执行 SELECT 1
        dataSource.setTestWhileIdle(true);
        dataSource.setTestOnBorrow(false);
        dataSource.setTestOnReturn(false);

        // PreparedStatement 缓存
        // 注意：MariaDB/MySQL 如果开启这个，建议大小不要设得太大
        dataSource.setPoolPreparedStatements(true);
        dataSource.setMaxPoolPreparedStatementPerConnectionSize(20);

        return dataSource;
    }
}
