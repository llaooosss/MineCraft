package com.company.iotmod;

import lombok.Value;

import java.io.FileInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
    private static final String FILE = "config/iotmod.properties";
    private static Properties props;

    public static synchronized Properties props() {
        if (props != null) return props;
        Properties p = new Properties();
        try {
            Path path = Path.of(FILE);
            if (Files.exists(path)) {
                try (FileInputStream in = new FileInputStream(path.toFile())) {
                    p.load(in);
                }
            }
        } catch (Exception ignored) {}

        override(p, "db.url", System.getenv("DB_URL"));
        override(p, "db.user", System.getenv("DB_USER"));
        override(p, "db.password", System.getenv("DB_PASSWORD"));
        override(p, "flyway.enabled", System.getenv("FLYWAY_ENABLED"));
        override(p, "storage.useJdbc", System.getenv("USE_JDBC"));

        p.putIfAbsent("db.url", "jdbc:postgresql://localhost:5432/mc");
        p.putIfAbsent("db.user", "mcuser");
        p.putIfAbsent("db.password", "mcpassword");
        p.putIfAbsent("flyway.enabled", "true");
        p.putIfAbsent("storage.useJdbc", "false");

        props = p;
        return props;
    }

    public static String get(String key) {
        return props().getProperty(key);
    }
    public static boolean getBool(String key) {
        return Boolean.parseBoolean(get(key));
    }

    private static void override(Properties p, String key, String val) {
        if (val != null && !val.isEmpty()) {
            p.setProperty(key, val);
        }
    }
}
