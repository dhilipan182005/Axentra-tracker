-- ============================================================================
-- V8__batch_year.sql
--
-- Adds batch_year INT NULL to batches.
-- Drops the unique constraint on batch_name alone.
-- Adds unique constraint on (batch_name, batch_year).
-- ============================================================================

ALTER TABLE batches ADD COLUMN batch_year INT NULL;

CREATE ALIAS IF NOT EXISTS DROP_BATCH_NAME_UNIQUE AS $$
void dropUnique(java.sql.Connection conn) throws java.sql.SQLException {
    try (java.sql.ResultSet rs = conn.createStatement().executeQuery(
        "SELECT CONSTRAINT_NAME FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS " +
        "WHERE TABLE_NAME = 'BATCHES' AND CONSTRAINT_TYPE = 'UNIQUE'")) {
        java.util.List<String> names = new java.util.ArrayList<>();
        while (rs.next()) {
            names.add(rs.getString(1));
        }
        for (String name : names) {
            conn.createStatement().execute("ALTER TABLE batches DROP CONSTRAINT " + name);
        }
    }
}
$$;

CALL DROP_BATCH_NAME_UNIQUE();
DROP ALIAS DROP_BATCH_NAME_UNIQUE;

ALTER TABLE batches ADD CONSTRAINT uk_batch_name_year UNIQUE (batch_name, batch_year);
