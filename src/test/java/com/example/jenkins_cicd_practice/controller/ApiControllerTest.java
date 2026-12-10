package com.example.jenkins_cicd_practice.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ApiControllerTest {

    private final ApiController controller = new ApiController();

    @Test
    @DisplayName("Health endpoint should return UP status")
    void testHealth() {

        Map<String, String> response = controller.health();

        assertNotNull(response);
        assertEquals("UP", response.get("status"));
        assertEquals(
            "Application is healthy and fine",
            response.get("message")
        );
    }

    @Test
    @DisplayName("Info endpoint should return application details")
    void testInfo() {

        Map<String, String> response = controller.info();

        assertEquals(
            "Jenkins CI/CD Practice",
            response.get("application")
        );

        assertEquals("Spring Boot", response.get("framework"));
        assertEquals("Java", response.get("language"));
    }

    @Test
    @DisplayName("Greet endpoint should return personalized message")
    void testGreet() {

        Map<String, String> response = controller.greet("Vansh");

        assertEquals(
            "Hello, Vansh! Welcome to Jenkins CI/CD.",
            response.get("message")
        );
    }

    @Test
    @DisplayName("Greet endpoint should support default name")
    void testGreetDefaultName() {

        Map<String, String> response = controller.greet("Developer");

        assertEquals(
            "Hello, Developer! Welcome to Jenkins CI/CD.",
            response.get("message")
        );
    }
}
