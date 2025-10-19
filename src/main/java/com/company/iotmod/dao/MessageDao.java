package com.company.iotmod.dao;

import org.jdbi.v3.sqlobject.statement.SqlUpdate;
import org.jdbi.v3.sqlobject.statement.GetGeneratedKeys;
import org.jdbi.v3.sqlobject.customizer.Bind;

import java.util.UUID;

public interface MessageDao {
    @SqlUpdate("INSERT INTO messages (uuid, text) VALUES (:uuid, :text)")
    @GetGeneratedKeys
    long insert(@Bind("uuid") UUID uuid, @Bind("text") String text);
}
