-- ============================================================================
-- V10__drop_batch_name_single_unique.sql
--
-- Drops any legacy single-column unique constraint or unique index on batches.batch_name.
-- Preserves uk_batch_name_year compound constraint on (batch_name, batch_year).
-- ============================================================================

ALTER TABLE batches DROP CONSTRAINT IF EXISTS UKT97D9NKIUJA6HX175VQJCRK07;
DROP INDEX IF EXISTS UKT97D9NKIUJA6HX175VQJCRK07_INDEX_1;
DROP INDEX IF EXISTS UKT97D9NKIUJA6HX175VQJCRK07;

CREATE ALIAS IF NOT EXISTS CLEANUP_BATCH_UNIQUE_INDEXES AS $$
void cleanupBatchUnique(java.sql.Connection conn) throws java.sql.SQLException {
    // 1. Drop old unique constraints
    try (java.sql.ResultSet rs = conn.createStatement().executeQuery(
        "SELECT CONSTRAINT_NAME FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS " +
        "WHERE UPPER(TABLE_NAME) = 'BATCHES' AND UPPER(CONSTRAINT_TYPE) = 'UNIQUE' " +
        "AND UPPER(CONSTRAINT_NAME) != 'UK_BATCH_NAME_YEAR'")) {
        java.util.List<String> names = new java.util.ArrayList<>();
        while (rs.next()) {
            names.add(rs.getString(1));
        }
        for (String name : names) {
            try {
                conn.createStatement().execute("ALTER TABLE batches DROP CONSTRAINT " + name);
            } catch (Exception ignored) {}
        }
    } catch (Exception ignored) {}

    // 2. Drop old unique indexes
    try (java.sql.ResultSet rs = conn.createStatement().executeQuery(
        "SELECT INDEX_NAME FROM INFORMATION_SCHEMA.INDEXES " +
        "WHERE UPPER(TABLE_NAME) = 'BATCHES' AND INDEX_TYPE_NAME LIKE '%UNIQUE%' " +
        "AND UPPER(INDEX_NAME) != 'UK_BATCH_NAME_YEAR' AND UPPER(INDEX_NAME) NOT LIKE '%UK_BATCH_NAME_YEAR%'")) {
        java.util.List<String> idxNames = new java.util.ArrayList<>();
        while (rs.next()) {
            idxNames.add(rs.getString(1));
        }
        for (String idx : idxNames) {
            try {
                conn.createStatement().execute("DROP INDEX " + idx);
            } catch (Exception ignored) {}
        }
    } catch (Exception ignored) {}
}
$$;

CALL CLEANUP_BATCH_UNIQUE_INDEXES();
DROP ALIAS CLEANUP_BATCH_UNIQUE_INDEXES;
