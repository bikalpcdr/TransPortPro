package com.transport.shared.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@Configuration
@ConditionalOnBean(MongoTemplate.class)
@EnableMongoAuditing
public class MongoConfig {
}
