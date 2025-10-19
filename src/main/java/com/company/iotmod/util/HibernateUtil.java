package com.company.iotmod.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.Properties;
import com.company.iotmod.Config;

public final class HibernateUtil {
    private static EntityManagerFactory emf;

    private HibernateUtil() {}

    public static void start() {
        if (emf != null) return;
        Properties p = new Properties();
        p.setProperty("jakarta.persistence.jdbc.url", Config.get("db.url"));
        p.setProperty("jakarta.persistence.jdbc.user", Config.get("db.user"));
        p.setProperty("jakarta.persistence.jdbc.password", Config.get("db.password"));
        emf = Persistence.createEntityManagerFactory("iotmodPU", p);
    }

    public static EntityManager getEntityManager() {
        if (emf == null) {
            throw new IllegalStateException("Hibernate not started");
        }

        return emf.createEntityManager();
    }

    public static void stop() {
        if (emf != null) {
            emf.close();
            emf = null;
        }
    }
}
