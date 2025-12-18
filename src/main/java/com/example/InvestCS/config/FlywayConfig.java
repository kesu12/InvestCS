package com.example.InvestCS.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
public class FlywayConfig {

    @Bean
    @Profile("!test")
    @ConditionalOnProperty(name = "spring.flyway.enabled", havingValue = "true", matchIfMissing = true)
    public FlywayMigrationStrategy flywayMigrationStrategy() {
        return flyway -> {
            try {
                flyway.validate();
            } catch (Exception e) {
                System.out.println("Flyway validation failed, proceeding with migration: " + e.getMessage());
            }

            flyway.migrate();
        };
    }

    @Bean
    @Profile("dev")
    @ConditionalOnProperty(name = "spring.flyway.enabled", havingValue = "true", matchIfMissing = true)
    public FlywayMigrationStrategy devFlywayMigrationStrategy() {
        return flyway -> {
            flyway.info();
            
            try {
                flyway.validate();
            } catch (Exception e) {
                System.out.println("Flyway validation failed in dev mode, proceeding with migration: " + e.getMessage());
            }

            flyway.migrate();

            flyway.info();
        };
    }
}

