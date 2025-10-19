package com.company.iotmod.db;

import com.company.iotmod.db.config.DbConfig;
import lombok.RequiredArgsConstructor;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.UUID;

@RequiredArgsConstructor
public final class JdbcMessageRepository {
    public static long save(UUID uuid, String text) throws Exception {
        DataSource ds = DbConfig.getDataSource();
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO messages (uuid, text) VALUES (?, ?) RETURNING id"
             )) {
            ps.setObject(1, uuid);
            ps.setString(2, text);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("id");
                }
            }
        }
        throw new RuntimeException("Failed to save message");
    }
}
