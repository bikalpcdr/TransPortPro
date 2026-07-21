package com.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * @author bikalpa.chaudharii
 * @project TransPortPro
 * @created 26/7/20
 */
@SpringBootApplication
public class ApiGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
        System.out.println("""
                ╔══════════════════════════════════════════════════╗
                ║  API Gateway Started Successfully!               ║
                ║  Port: 8080                                      ║
                ║  Routes: /api/**, /auth/**                       ║
                ║  Security Enabled                                ║
                ╚══════════════════════════════════════════════════╝
                """);
    }
}
