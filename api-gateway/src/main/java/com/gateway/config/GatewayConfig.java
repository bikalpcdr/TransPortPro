package com.gateway.config;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import reactor.core.publisher.Mono;

import java.util.Objects;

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
                // User Service - Auth Routes: /user-service/auth/** -> /auth/**
                .route("user-service-auth", r -> r
                        .path("/user-service/auth/**")
                        .filters(f -> f
                                .rewritePath("/user-service/(?<segment>.*)", "/${segment}")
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

                // User Service - User Routes: /user-service/api/users/** -> /api/users/**
                .route("user-service-users", r -> r
                        .path("/user-service/api/users/**")
                        .filters(f -> f
                                .rewritePath("/user-service/(?<segment>.*)", "/${segment}")
                                .circuitBreaker(config -> config
                                        .setName("userServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/users"))
                                .requestRateLimiter(config -> config
                                        .setRateLimiter(redisRateLimiter())
                                        .setKeyResolver(userKeyResolver())))
                        .uri("lb://USER-SERVICE"))

                // Driver Service Routes: /driver-service/api/drivers/** -> /api/drivers/**
                .route("driver-service", r -> r
                        .path("/driver-service/api/drivers/**")
                        .filters(f -> f
                                .rewritePath("/driver-service/(?<segment>.*)", "/${segment}")
                                .circuitBreaker(config -> config
                                        .setName("driverServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/drivers"))
                                .requestRateLimiter(config -> config
                                        .setRateLimiter(redisRateLimiter())
                                        .setKeyResolver(userKeyResolver())))
                        .uri("lb://DRIVER-SERVICE"))

                // Booking Service Routes: /booking-service/api/bookings/** -> /api/bookings/**
                .route("booking-service", r -> r
                        .path("/booking-service/api/bookings/**")
                        .filters(f -> f
                                .rewritePath("/booking-service/(?<segment>.*)", "/${segment}")
                                .circuitBreaker(config -> config
                                        .setName("bookingServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/bookings"))
                                .requestRateLimiter(config -> config
                                        .setRateLimiter(redisRateLimiter())
                                        .setKeyResolver(userKeyResolver())))
                        .uri("lb://BOOKING-SERVICE"))

                // Matching Service Routes: /matching-service/api/matching/** -> /api/matching/**
                .route("matching-service", r -> r
                        .path("/matching-service/api/matching/**")
                        .filters(f -> f
                                .rewritePath("/matching-service/(?<segment>.*)", "/${segment}")
                                .circuitBreaker(config -> config
                                        .setName("matchingServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/matching")))
                        .uri("lb://MATCHING-SERVICE"))

                // Payment Service Routes: /payment-service/api/payments/** -> /api/payments/**
                .route("payment-service", r -> r
                        .path("/payment-service/api/payments/**")
                        .filters(f -> f
                                .rewritePath("/payment-service/(?<segment>.*)", "/${segment}")
                                .circuitBreaker(config -> config
                                        .setName("paymentServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/payments"))
                                .requestRateLimiter(config -> config
                                        .setRateLimiter(redisRateLimiter())
                                        .setKeyResolver(userKeyResolver())))
                        .uri("lb://PAYMENT-SERVICE"))

                // Tracking Service REST Routes: /tracking-service/api/tracking/** -> /api/tracking/**
                .route("tracking-service-rest", r -> r
                        .path("/tracking-service/api/tracking/**")
                        .filters(f -> f
                                .rewritePath("/tracking-service/(?<segment>.*)", "/${segment}")
                                .circuitBreaker(config -> config
                                        .setName("trackingServiceCircuitBreaker")))
                        .uri("lb://TRACKING-SERVICE"))

                // Tracking Service WebSocket Routes: /tracking-service/ws/tracking/** -> /ws/tracking/**
                .route("tracking-service-ws", r -> r
                        .path("/tracking-service/ws/tracking/**")
                        .filters(f -> f
                                .rewritePath("/tracking-service/(?<segment>.*)", "/${segment}"))
                        .uri("lb://TRACKING-SERVICE"))

                // Notification Service Routes: /notification-service/api/notifications/** -> /api/notifications/**
                .route("notification-service", r -> r
                        .path("/notification-service/api/notifications/**")
                        .filters(f -> f
                                .rewritePath("/notification-service/(?<segment>.*)", "/${segment}"))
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
                userId = Objects.requireNonNull(exchange.getRequest().getRemoteAddress()).getAddress().getHostAddress();
            }
            return Mono.just(userId);
        };
    }
}
