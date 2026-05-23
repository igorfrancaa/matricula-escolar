package com.escola.util;

import io.github.cdimascio.dotenv.Dotenv;

import java.util.HashMap;
import java.util.Map;

/**
 * Carrega variáveis de ambiente do arquivo .env
 * e as disponibiliza para configuração do Hibernate em runtime.
 */
public class EnvConfig {

    private static final Dotenv dotenv = Dotenv.configure()
            .ignoreIfMissing()
            .load();

    private EnvConfig() {}

    public static String get(String key) {
        String value = dotenv.get(key);
        if (value == null || value.isBlank()) {
            value = System.getenv(key);
        }
        if (value == null || value.isBlank()) {
            throw new RuntimeException("Variável de ambiente não encontrada: " + key +
                    "\nVerifique seu arquivo .env");
        }
        return value;
    }

    /**
     * Retorna as propriedades de conexão para sobrescrever o persistence.xml em runtime.
     */
    public static Map<String, Object> getJpaProperties() {
        Map<String, Object> props = new HashMap<>();

        String host = get("DB_HOST");
        String port = get("DB_PORT");
        String name = get("DB_NAME");
        String user = get("DB_USER");
        String pass = get("DB_PASSWORD");

        String url = String.format(
            "jdbc:mysql://%s:%s/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Sao_Paulo&createDatabaseIfNotExist=true",
            host, port, name
        );

        props.put("jakarta.persistence.jdbc.url",      url);
        props.put("jakarta.persistence.jdbc.user",     user);
        props.put("jakarta.persistence.jdbc.password", pass);

        return props;
    }
}
