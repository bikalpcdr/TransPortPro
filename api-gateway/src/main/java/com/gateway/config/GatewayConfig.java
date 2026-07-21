package com.gateway.config;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import reactor.core.publisher.Mono;

/**
 * @author bikalpa.chaudharii
 * @project TransPortPro
 * @created 26/7/20
 */
@Configuration
public class GatewayConfig {
    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // User Service Routes
                .route("user-service", r -> r
                        .path("/api/users/**", "/auth/**")
                        .filters(f -> f
                                .circuitBreaker(config -> config
                                        .setName("userServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/users"))
                                .retry(config -> config
                                        .setRetries(3)
                                        .setStatuses(HttpStatus.SERVICE_UNAVAILABLE))
                                .requestRateLimiter(config -> config
                                        .setRateLimiter(redisRateLimiter())
                                        .setKeyResolver(userKeyResolver())))
                        .uri("lb://USER-SERVICE"))

                // Driver Service Routes
                .route("driver-service", r -> r
                        .path("/api/drivers/**")
                        .filters(f -> f
                                .circuitBreaker(config -> config
                                        .setName("driverServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/drivers"))
                                .requestRateLimiter(config -> config
                                        .setRateLimiter(redisRateLimiter())
                                        .setKeyResolver(userKeyResolver())))
                        .uri("lb://DRIVER-SERVICE"))

                // Booking Service Routes
                .route("booking-service", r -> r
                        .path("/api/bookings/**")
                        .filters(f -> f
                                .circuitBreaker(config -> config
                                        .setName("bookingServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/bookings"))
                                .requestRateLimiter(config -> config
                                        .setRateLimiter(redisRateLimiter())
                                        .setKeyResolver(userKeyResolver())))
                        .uri("lb://BOOKING-SERVICE"))

                // Matching Service Routes
                .route("matching-service", r -> r
                        .path("/api/matching/**")
                        .filters(f -> f
                                .circuitBreaker(config -> config
                                        .setName("matchingServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/matching")))
                        .uri("lb://MATCHING-SERVICE"))

                // Payment Service Routes
                .route("payment-service", r -> r
                        .path("/api/payments/**")
                        .filters(f -> f
                                .circuitBreaker(config -> config
                                        .setName("paymentServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/payments"))
                                .requestRateLimiter(config -> config
                                        .setRateLimiter(redisRateLimiter())
                                        .setKeyResolver(userKeyResolver())))
                        .uri("lb://PAYMENT-SERVICE"))

                // Tracking Service REST Routes
                .route("tracking-service-rest", r -> r
                        .path("/api/tracking/**")
                        .filters(f -> f
                                .circuitBreaker(config -> config
                                        .setName("trackingServiceCircuitBreaker")))
                        .uri("lb://TRACKING-SERVICE"))

                // Tracking Service WebSocket Routes
                .route("tracking-service-ws", r -> r
                        .path("/ws/tracking/**")
                        .uri("lb://TRACKING-SERVICE"))

                // Notification Service Routes
                .route("notification-service", r -> r
                        .path("/api/notifications/**")
                        .uri("lb://NOTIFICATION-SERVICE"))

                .build();
    }

    @Bean
    public RedisRateLimiter redisRateLimiter() {
        return new RedisRateLimiter(10, 20, 1);
    }

    @Bean
    public KeyResolver userKeyResolver() {
        return exchange -> {
            String userId = exchange.getRequest().getHeaders().getFirst("X-User-Id");
            if (userId == null) {
                userId = exchange.getRequest().getRemoteAddress().getAddress().getHostAddress();
            }
            return Mono.just(userId);
        };
    }
}
