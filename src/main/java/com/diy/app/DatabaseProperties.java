package com.diy.app;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Map;
import java.util.Properties;

/**
 * DB 접속 정보. 환경변수가 있으면 환경변수를, 없으면 application.properties의 값을 쓴다.
 */
public record DatabaseProperties(
        String url,
        String username,
        String password
) {
    public static DatabaseProperties load() {
        final Properties defaults = new Properties();

        try (final InputStream input = DatabaseProperties.class.getResourceAsStream("/application.properties")) {
            defaults.load(input);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return of(defaults, System.getenv());
    }

    static DatabaseProperties of(final Properties defaults, final Map<String, String> env) {
        return new DatabaseProperties(
                env.getOrDefault("DB_URL", defaults.getProperty("db.url")),
                env.getOrDefault("DB_USERNAME", defaults.getProperty("db.username")),
                env.getOrDefault("DB_PASSWORD", defaults.getProperty("db.password"))
        );
    }
}
