package jjcet.attendance;

import lombok.Generated;
import org.flywaydb.core.Flyway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableScheduling;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.Arrays;

@SpringBootApplication
@EnableScheduling
@EnableCaching
public class AttendanceSystemApplication {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(AttendanceSystemApplication.class);

    @Autowired(required = false)
    private Environment environment;

    @Autowired(required = false)
    private DataSource dataSource;

    @Autowired(required = false)
    private Flyway flyway;

    public static void main(String[] args) {
        SpringApplication.run(AttendanceSystemApplication.class, (String[])args);
    }

    public static void dropBatchUniqueConstraints(java.sql.Connection conn) throws java.sql.SQLException {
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

    public static void cleanupBatchUniqueIndexes(java.sql.Connection conn) throws java.sql.SQLException {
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

    @EventListener(value={ApplicationReadyEvent.class})
    public void onStartup() {
        String profiles = environment != null && environment.getActiveProfiles().length > 0
                ? Arrays.toString(environment.getActiveProfiles())
                : "[default]";

        String dbUrl = "Unknown";
        if (dataSource != null) {
            try (Connection conn = dataSource.getConnection()) {
                dbUrl = conn.getMetaData().getURL();
                if (dbUrl != null && dbUrl.contains("?")) {
                    dbUrl = dbUrl.substring(0, dbUrl.indexOf("?"));
                }
            } catch (Exception e) {
                dbUrl = "Error reading DB URL";
            }
        }

        String flywayVersion = (flyway != null && flyway.info() != null && flyway.info().current() != null)
                ? flyway.info().current().getVersion().toString()
                : "Not available";

        log.info("========================================");
        log.info("APPLICATION STARTED");
        log.info("Active Profile: {}", profiles);
        log.info("Database URL: {}", dbUrl);
        log.info("Flyway Version Applied: {}", flywayVersion);
        log.info("JWT INITIALIZED");
        log.info("CORS LOADED");
        log.info("========================================");
    }
}
