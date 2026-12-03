/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.boot.CommandLineRunner
 *  org.springframework.context.annotation.Bean
 *  org.springframework.context.annotation.Configuration
 *  org.springframework.core.annotation.Order
 */
package jjcet.attendance.config;

import jjcet.attendance.repository.BatchRepository;
import jjcet.attendance.repository.DepartmentRepository;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

@Configuration
@Order(value=2)
public class DataInitializer {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);
    private final DepartmentRepository departmentRepository;
    private final BatchRepository batchRepository;

    @Bean
    CommandLineRunner initDatabase() {
        return args -> {
            try {
                log.info("Starting database seed process...");
                log.info("Database seed process completed successfully.");
            }
            catch (Exception e) {
                log.error("Failed to execute database seeder. This may happen if the database is temporarily unreachable: {}", (Object)e.getMessage(), (Object)e);
            }
        };
    }

    @Generated
    public DataInitializer(DepartmentRepository departmentRepository, BatchRepository batchRepository) {
        this.departmentRepository = departmentRepository;
        this.batchRepository = batchRepository;
    }
}
