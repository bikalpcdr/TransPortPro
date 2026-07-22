package com.transport.shared.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.retry.backoff.ExponentialBackOffPolicy;
import org.springframework.retry.policy.SimpleRetryPolicy;
import org.springframework.retry.support.RetryTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * @author bikalpa.chaudharii
 * @project TransPortPro
 * @created 26/7/22
 */
@Configuration
@EnableRetry
@Slf4j
public class RetryConfig {
    @Bean(name = "cloudinaryRetryTemplate")
    public RetryTemplate cloudinaryRetryTemplate() {
        RetryTemplate retryTemplate = new RetryTemplate();

        Map<Class<? extends Throwable>, Boolean> retryableExceptions = new HashMap<>();
        retryableExceptions.put(Exception.class, true);

        SimpleRetryPolicy retryPolicy = new SimpleRetryPolicy(2, retryableExceptions); // Reduced from 3
        retryTemplate.setRetryPolicy(retryPolicy);

        ExponentialBackOffPolicy backOffPolicy = new ExponentialBackOffPolicy();
        backOffPolicy.setInitialInterval(500);   // Reduced from 1000ms
        backOffPolicy.setMultiplier(1.5);        // Reduced from 2
        backOffPolicy.setMaxInterval(3000);      // Reduced from 10000ms
        retryTemplate.setBackOffPolicy(backOffPolicy);

        return retryTemplate;
    }

    @Bean(name = "emailRetryTemplate")
    public RetryTemplate emailRetryTemplate() {
        RetryTemplate retryTemplate = new RetryTemplate();

        Map<Class<? extends Throwable>, Boolean> retryableExceptions = new HashMap<>();
        retryableExceptions.put(Exception.class, true);

        SimpleRetryPolicy retryPolicy = new SimpleRetryPolicy(1, retryableExceptions); // Reduced from 2
        retryTemplate.setRetryPolicy(retryPolicy);

        ExponentialBackOffPolicy backOffPolicy = new ExponentialBackOffPolicy();
        backOffPolicy.setInitialInterval(1000);  // Reduced from 2000ms
        backOffPolicy.setMultiplier(1.2);        // Reduced from 1.5
        backOffPolicy.setMaxInterval(2000);      // Reduced from 8000ms
        retryTemplate.setBackOffPolicy(backOffPolicy);

        return retryTemplate;
    }
}
