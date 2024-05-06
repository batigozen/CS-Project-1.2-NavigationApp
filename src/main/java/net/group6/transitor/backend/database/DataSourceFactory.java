package net.group6.transitor.backend.database;

import java.util.HashMap;
import java.util.Map;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public class DataSourceFactory {

    private Map<String, HikariDataSource> dataSources = new HashMap<>();

    public HikariDataSource getDataSource(String name) {
        return dataSources.get(name);
    }

    public HikariDataSource createDataSource(String name, String jdbcUrl) {
        HikariConfig config = new HikariConfig();
        config.setPoolName(name);
        config.setJdbcUrl(jdbcUrl);
        config.addDataSourceProperty("foreign_keys", "true"); // Attempt to enable FKs directly if the driver supports
        config.setConnectionInitSql("PRAGMA foreign_keys = ON;");

        HikariDataSource dataSource = new HikariDataSource(config);

        dataSources.put(name, dataSource);
        return dataSource;
    }

    public void shutdown() {
        for (HikariDataSource ds : dataSources.values()) {
            if (ds != null && !ds.isClosed()) {
                ds.close();
            }
        }
    }
}
