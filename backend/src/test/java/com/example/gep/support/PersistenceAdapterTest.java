package com.example.gep.support;

import com.example.gep.infrastructure.persistence.JpaConfig;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

/**
 * JPA slice test against a real PostgreSQL container (Flyway migrations included).
 *
 * <p>{@code replace = NONE}: keep the container DataSource instead of an embedded database, so the
 * SQL, constraints and migrations tested are the production ones. Each test runs in a transaction
 * that is rolled back at the end. Import the adapter and its MapStruct mapper in the test class.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({ TestcontainersConfiguration.class, JpaConfig.class })
public @interface PersistenceAdapterTest {
}
