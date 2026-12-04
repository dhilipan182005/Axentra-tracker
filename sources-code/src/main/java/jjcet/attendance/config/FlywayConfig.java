package jjcet.attendance.config;

import jakarta.persistence.EntityManagerFactory;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.output.MigrateResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
public class FlywayConfig {

    private static final Logger log = LoggerFactory.getLogger(FlywayConfig.class);

    @Bean(name = "flyway")
    public Flyway flyway(DataSource dataSource) {
        log.info("Executing Flyway migrations on startup...");
        Flyway flyway = Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration")
                .baselineOnMigrate(true)
                .baselineVersion("0")
                .load();

        flyway.repair();
        MigrateResult result = flyway.migrate();
        String currentVersion = flyway.info().current() != null
                ? flyway.info().current().getVersion().toString()
                : "None";
        log.info("Flyway migration completed. Migrations executed: {}, Applied Flyway Version: {}",
                result.migrationsExecuted, currentVersion);

        return flyway;
    }

    @Bean
    public static BeanFactoryPostProcessor entityManagerDependsOnFlyway() {
        return beanFactory -> {
            for (String beanName : beanFactory.getBeanNamesForType(EntityManagerFactory.class, true, false)) {
                BeanDefinition bd = beanFactory.getBeanDefinition(beanName);
                String[] existing = bd.getDependsOn();
                if (existing == null || existing.length == 0) {
                    bd.setDependsOn("flyway");
                } else {
                    String[] updated = new String[existing.length + 1];
                    System.arraycopy(existing, 0, updated, 0, existing.length);
                    updated[existing.length] = "flyway";
                    bd.setDependsOn(updated);
                }
            }
        };
    }
}
