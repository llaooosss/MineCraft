package com.company.iotmod.db.config;

import com.company.iotmod.Config;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;

public final class DbConfig {
    private static HikariDataSource ds;

    private DbConfig() {}

    public static DataSource getDataSource() {
        if (ds != null) return ds;
        HikariConfig hc = new HikariConfig();
        hc.setJdbcUrl(Config.get("db.url"));
        hc.setUsername(Config.get("db.user"));
        hc.setPassword(Config.get("db.password"));
        hc.setMaximumPoolSize(5);
        ds = new HikariDataSource(hc);
        return ds;
    }

    public static void close() {
        if (ds != null) { ds.close(); ds = null; }
    }
}
