package com.smartpantry.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the Smart Pantry Spring Boot backend.
 * The @SpringBootApplication annotation enables auto-configuration
 * and component scanning for controllers, services, and models.
 */
@SpringBootApplication
public class SmartPantryBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartPantryBackendApplication.class, args);
    }
}
