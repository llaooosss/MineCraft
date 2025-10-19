package com.company.iotmod.db;

import com.company.iotmod.db.config.DbConfig;
import lombok.RequiredArgsConstructor;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.postgres.PostgresPlugin;
import org.jdbi.v3.sqlobject.SqlObjectPlugin;

@RequiredArgsConstructor
public final class JdbiFactory {
    private static Jdbi jdbi;

    public static synchronized Jdbi get() {
        if (jdbi == null) {
            jdbi = Jdbi.create(DbConfig.getDataSource())
                    .installPlugin(new SqlObjectPlugin())
                    .installPlugin(new PostgresPlugin());
        }
        return jdbi;
    }
}