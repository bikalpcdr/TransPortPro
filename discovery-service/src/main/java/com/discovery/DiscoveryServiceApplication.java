package com.discovery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * @author bikalpa.chaudharii
 * @project TransPortPro
 * @created 26/7/20
 */
@SpringBootApplication
@EnableEurekaServer
public class DiscoveryServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(DiscoveryServiceApplication.class, args);
        System.out.println("""
                ╔═══════════════════════════════════════════════════════╗
                ║  Discovery Service Started Successfully!              ║
                ║  Eureka Dashboard: http://localhost:8761              ║
                ║  Service Registry Active                              ║
                ╚═══════════════════════════════════════════════════════╝
                """);
    }
}
