package com.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Objects;

/**
 * @author bikalpa.chaudharii
 * @project TransPortPro
 * @created 26/7/20
 */
@Component
@Slf4j
public class LoggingFilter implements GatewayFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        long startTime = System.currentTimeMillis();

        String method = exchange.getRequest().getMethod().name();
        String path = exchange.getRequest().getURI().getPath();
        String queryParams = exchange.getRequest().getURI().getQuery();

        log.info("Incoming Request: {} {} {}", method, path,
                queryParams != null ? "?" + queryParams : "");

        return chain.filter(exchange).then(Mono.fromRunnable(() -> {
            long duration = System.currentTimeMillis() - startTime;
            int status = Objects.requireNonNull(exchange.getResponse().getStatusCode()).value();

            log.info("Response: {} {} - Status: {} - Time: {}ms",
                    method, path, status, duration);
        }));
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
