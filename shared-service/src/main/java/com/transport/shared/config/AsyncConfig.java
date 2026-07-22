package com.transport.shared.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * @author bikalpa.chaudharii
 * @project TransPortPro
 * @created 26/7/22
 */

@Configuration
@EnableAsync
@Slf4j
public class AsyncConfig {

    @Bean(name = "cloudinaryExecutor")
    public Executor cloudinaryExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);        // Increased from 2
        executor.setMaxPoolSize(15);       // Increased from 5
        executor.setQueueCapacity(200);    // Increased from 100
        executor.setThreadNamePrefix("Cloudinary-");
        executor.setRejectedExecutionHandler(
                (r, executor1) -> log.warn("Cloudinary task rejected, thread pool is full"));
        executor.initialize();
        return executor;
    }

    @Bean(name = "emailExecutor")
    public Executor emailExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(8);        // Increased from 3
        executor.setMaxPoolSize(25);       // Increased from 10
        executor.setQueueCapacity(500);    // Increased from 200
        executor.setThreadNamePrefix("Email-");
        executor.setRejectedExecutionHandler(
                (r, executor1) -> log.warn("Email task rejected, thread pool is full"));
        executor.initialize();
        return executor;
    }

    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);       // Increased from 5
        executor.setMaxPoolSize(50);       // Increased from 20
        executor.setQueueCapacity(1000);   // Increased from 500
        executor.setThreadNamePrefix("Async-");
        executor.setRejectedExecutionHandler(
                (r, executor1) -> log.warn("General async task rejected, thread pool is full"));
        executor.initialize();
        return executor;
    }
}
