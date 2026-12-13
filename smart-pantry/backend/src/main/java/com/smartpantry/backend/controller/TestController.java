package com.smartpantry.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Simple test REST controller to verify that the Smart Pantry backend server
 * starts up and responds to HTTP GET requests.
 */
@RestController
public class TestController {

    // Handles GET requests to http://localhost:8080/ and http://localhost:8080/api/test
    @GetMapping({"/", "/api/test"})
    public String testBackend() {
        return "Smart Pantry Backend is Running!";
    }
}
