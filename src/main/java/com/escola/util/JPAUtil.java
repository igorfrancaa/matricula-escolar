package com.escola.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.Map;

/**
 * Gerencia o ciclo de vida do EntityManagerFactory (singleton).
 * As propriedades do .env sobrescrevem o persistence.xml em runtime.
 */
public class JPAUtil {

    private static EntityManagerFactory factory;

    private JPAUtil() {}

    public static EntityManagerFactory getFactory() {
        if (factory == null || !factory.isOpen()) {
            Map<String, Object> props = EnvConfig.getJpaProperties();
            factory = Persistence.createEntityManagerFactory("escolaPU", props);
        }
        return factory;
    }

    public static EntityManager getEntityManager() {
        return getFactory().createEntityManager();
    }

    public static void close() {
        if (factory != null && factory.isOpen()) {
            factory.close();
        }
    }
}
