package com.gik.settingsstorage.integration;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlywayMigrationTest extends IntegrationTestSupport {

    @Test
    void appliesAllMigrations() {
        List<String> versions = jdbcTemplate.queryForList(
                "SELECT version FROM flyway_schema_history WHERE success = TRUE ORDER BY installed_rank",
                String.class);

        // Flyway 12 also records a row without a version for creating its schema-history table.
        assertEquals(List.of("1", "2", "3", "4", "5"),
                versions.stream().filter(java.util.Objects::nonNull).toList());
    }

    @Test
    void createsExpectedTablesAndColumns() {
        List<String> tables = jdbcTemplate.queryForList(
                "SELECT LOWER(table_name) FROM information_schema.tables "
                        + "WHERE LOWER(table_schema) = 'public'", String.class);

        assertTrue(tables.contains("accounts"));
        assertTrue(tables.contains("users"));
        assertTrue(tables.contains("applications"));
        assertTrue(tables.contains("settings"));

        assertTrue(hasColumn("accounts", "active"));
        assertTrue(hasColumn("applications", "active"));
        assertTrue(hasColumn("settings", "active"));
    }

    @Test
    void settingsApplicationIdIsNotNull() {
        String nullable = jdbcTemplate.queryForObject(
                "SELECT is_nullable FROM information_schema.columns "
                        + "WHERE LOWER(table_schema) = 'public' "
                        + "AND LOWER(table_name) = 'settings' AND LOWER(column_name) = 'application_id'",
                String.class);

        assertEquals("NO", nullable);
    }

    @Test
    void storesAccountRoleAsInteger() {
        String dataType = jdbcTemplate.queryForObject(
                "SELECT data_type FROM information_schema.columns "
                        + "WHERE LOWER(table_schema) = 'public' "
                        + "AND LOWER(table_name) = 'accounts' AND LOWER(column_name) = 'role'",
                String.class);

        assertEquals("INTEGER", dataType.toUpperCase());
    }

    private boolean hasColumn(String table, String column) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.columns "
                        + "WHERE LOWER(table_schema) = 'public' "
                        + "AND LOWER(table_name) = ? AND LOWER(column_name) = ?",
                Integer.class, table, column);

        return count != null && count == 1;
    }
}
