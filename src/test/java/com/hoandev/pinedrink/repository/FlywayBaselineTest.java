package com.hoandev.pinedrink.repository;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationVersion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@EnabledIfEnvironmentVariable(named = "PINE_BASELINE_MYSQL_URL",
        matches = "jdbc:mysql://127[.]0[.]0[.]1:13306/pine_drink_baseline_check")
class FlywayBaselineTest {
    @Test
    void newDatabaseRunsFourMigrationsAndValidatesOnRestart() {
        var dataSource = new DriverManagerDataSource(
                System.getenv("PINE_BASELINE_MYSQL_URL"),
                System.getenv("PINE_ATTENDANCE_MYSQL_USER"),
                System.getenv("PINE_ATTENDANCE_MYSQL_PASSWORD"));
        var flyway = Flyway.configure().dataSource(dataSource)
                .locations("classpath:db/migration")
                .placeholders(Map.of("minioPublicUrl", "http://localhost:19000", "minioEndpoint", "http://localhost:19000"))
                .load();
        var jdbc = JdbcClient.create(dataSource);

        assertThat(flyway.migrate().migrationsExecuted).isEqualTo(4);
        assertThat(flyway.info().applied()).extracting(info -> info.getVersion())
                .containsExactly(MigrationVersion.fromVersion("20"), MigrationVersion.fromVersion("21"),
                        MigrationVersion.fromVersion("22"), MigrationVersion.fromVersion("23"));
        assertThat(jdbc.sql("SELECT script FROM flyway_schema_history WHERE version = '20'").query(String.class).single())
                .isEqualTo("B20__pine_drink_schema_and_seed.sql");

        assertThat(jdbc.sql("SELECT COUNT(*) FROM pr_product WHERE code LIKE 'TEST-PROD-%'").query(Long.class).single())
                .isEqualTo(2000);
        assertThat(jdbc.sql("SELECT COUNT(*) FROM hr_payroll_payment").query(Long.class).single()).isZero();
        assertThat(jdbc.sql("SELECT code FROM ia_permission").query(String.class).list())
                .contains("PAYROLL_MANAGE", "REPORT_CREATE", "RECONCILIATION_APPROVE");

        flyway.validate();
        assertThat(flyway.migrate().migrationsExecuted).isZero();
    }
}
