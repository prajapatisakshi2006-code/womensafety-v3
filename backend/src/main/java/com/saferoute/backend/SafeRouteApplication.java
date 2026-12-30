package com.saferoute.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SafeRouteApplication {

    public static void main(String[] args) {
        SpringApplication.run(SafeRouteApplication.class, args);
        System.out.println("==========================================================");
        System.out.println("  SafeRoute Backend is running on http://localhost:8080");
        System.out.println("  Swagger UI Docs: http://localhost:8080/swagger-ui/index.html");
        System.out.println("  Health Endpoint: http://localhost:8080/api/health");
        System.out.println("==========================================================");
    }
}
