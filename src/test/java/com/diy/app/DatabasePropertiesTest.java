package com.diy.app;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class DatabasePropertiesTest {
    private final Properties defaults = new Properties();

    DatabasePropertiesTest() {
        defaults.setProperty("db.url", "jdbc:h2:mem:testdb");
        defaults.setProperty("db.username", "sa");
        defaults.setProperty("db.password", "");
    }

    @Test
    @DisplayName("환경변수가 없으면 기본값을 쓴다")
    void 환경변수가_없으면_기본값을_쓴다() {
        assertThat(DatabaseProperties.of(defaults, Map.of()))
                .isEqualTo(new DatabaseProperties("jdbc:h2:mem:testdb", "sa", ""));
    }

    @Test
    @DisplayName("환경변수가 있으면 환경변수가 우선한다")
    void 환경변수가_있으면_환경변수가_우선한다() {
        final Map<String, String> env = Map.of(
                "DB_URL", "jdbc:mysql://localhost:3306/diy",
                "DB_USERNAME", "root",
                "DB_PASSWORD", "root"
        );
        assertThat(DatabaseProperties.of(defaults, env))
                .isEqualTo(new DatabaseProperties("jdbc:mysql://localhost:3306/diy", "root", "root"));
    }

}