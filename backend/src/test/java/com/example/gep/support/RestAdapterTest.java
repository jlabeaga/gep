package com.example.gep.support;

import com.example.gep.infrastructure.config.ClockConfig;
import com.example.gep.infrastructure.security.CurrentUser;
import com.example.gep.infrastructure.security.JwtConfig;
import com.example.gep.infrastructure.security.ProblemDetailSecurityHandler;
import com.example.gep.infrastructure.security.SecurityConfig;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.annotation.AliasFor;

/**
 * Web slice test of a controller: only the MVC layer is started (controller, advice, JSON, security),
 * no database. Use cases are replaced with {@code @MockitoBean}.
 *
 * <p>The real security configuration is imported, so tests also check that endpoints are protected.
 * Authenticate a request with {@code .with(jwt().jwt(j -> j.subject("1")).authorities(...))}.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@WebMvcTest
@Import({ SecurityConfig.class, JwtConfig.class, ProblemDetailSecurityHandler.class, CurrentUser.class,
        ClockConfig.class })
public @interface RestAdapterTest {

    /** Controllers under test. */
    @AliasFor(annotation = WebMvcTest.class, attribute = "controllers")
    Class<?>[] value() default {};
}
