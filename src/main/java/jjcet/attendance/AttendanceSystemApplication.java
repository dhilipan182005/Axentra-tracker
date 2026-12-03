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
