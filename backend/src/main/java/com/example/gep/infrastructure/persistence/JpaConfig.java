package com.example.gep.infrastructure.persistence;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/** Enables {@code @CreatedDate} / {@code @LastModifiedDate} on {@link AuditableEntity}. */
@Configuration
@EnableJpaAuditing
public class JpaConfig {
}
