package com.example.jenkins_cicd_practice.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
public class ApiController{
   @GetMapping("/")
   public String home(){
      return "Jenkins  CI/CD PRATICE API is running!";
}
    @GetMapping("/api/health")
    public Map<String, String> health() {
        return Map.of(
            "status", "UP",
            "message", "Application is healthy"
        );
    }
    @GetMapping("/api/info")
    public Map<String, String> info() {
        return Map.of(
            "application", "Jenkins CI/CD Practice",
            "framework", "Spring Boot",
            "language", "Java"
        );
    } @GetMapping("/api/greet")
    public Map<String, String> greet(
            @RequestParam(defaultValue = "Developer") String name) {

        return Map.of(
            "message", "Hello, " + name + "! Welcome to Jenkins CI/CD-automatic build test!."
        );
    }
}
