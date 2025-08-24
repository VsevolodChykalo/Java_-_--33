package com.example.ordermanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.core.env.Environment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import com.example.ordermanagement.config.AppSecurityProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SpringBootApplication
@EnableConfigurationProperties(AppSecurityProperties.class)
public class OrderManagementApplication implements CommandLineRunner {
    private static final Logger logger = LoggerFactory.getLogger(OrderManagementApplication.class);

    @Autowired
    private Environment environment;

    @Autowired
    private AppSecurityProperties securityProperties;

    public static void main(String[] args) {
        logger.info("Starting Order Management Application...");
        SpringApplication app = new SpringApplication(OrderManagementApplication.class);

        // Force dev profile if none specified
        if (System.getProperty("spring.profiles.active") == null) {
            System.setProperty("spring.profiles.active", "dev");
            logger.info("No profile specified, setting to 'dev'");
        }

        app.run(args);
        logger.info("Order Management Application started successfully");
    }

    @Override
    public void run(String... args) throws Exception {
        logger.info("=== Application Configuration ===");
        logger.info("Active profiles: {}", String.join(", ", environment.getActiveProfiles()));
        logger.info("Default profiles: {}", String.join(", ", environment.getDefaultProfiles()));
        logger.info("JWT Secret configured: {}", securityProperties.getSecret() != null ? "YES" : "NO");
        logger.info("JWT Issuer: {}", securityProperties.getIssuer());
        logger.info("JWT Expiration: {} seconds", securityProperties.getExpirationSeconds());
        logger.info("=================================");
    }
}
