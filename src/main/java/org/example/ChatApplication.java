package org.example;

import org.example.chat.service.AuthService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ChatApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChatApplication.class, args);
    }

    /**
     * Data Seeder: Uses AuthService to create default users safely.
     */
    @Bean
    CommandLineRunner init(AuthService authService) {
        return args -> {
            try {
                // Attempt to create User 1
                if (!authService.userExists("user1")) {
                    authService.registerUser("user1", "password");
                    System.out.println("Test user 'user1' created.");
                }

                // Attempt to create User 2
                if (!authService.userExists("user2")) {
                    authService.registerUser("user2", "password");
                    System.out.println("Test user 'user2' created.");
                }

            } catch (Exception e) {
                System.err.println("Error seeding data: " + e.getMessage());
            }
        };
    }
}