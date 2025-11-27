package org.example.chat.config;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

@Slf4j
@Component
public class DatabaseConnector {

    @Value("${spring.datasource.url}")
    private String url;

    @Value("${spring.datasource.username}")
    private String username;

    @Value("${spring.datasource.password}")
    private String password;

    /**
     * This method runs automatically after the application starts.
     * It attempts to establish a raw JDBC connection to verify settings.
     */
    @PostConstruct
    public void testConnection() {
        log.info("Testing Database Connection...");

        try (Connection connection = DriverManager.getConnection(url, username, password)) {
            if (connection.isValid(2)) {
                log.info("JDBC Connection Successful! Connected to: {}", url);
                log.info("Database Product: {}", connection.getMetaData().getDatabaseProductName());
            } else {
                log.error("Connection established but validation failed.");
            }
        } catch (SQLException e) {
            log.error("FAILED to connect to the database.");
            log.error("Error Message: {}", e.getMessage());
            log.error("Check your application.properties and ensure PostgreSQL is running.");
        }
    }
}
