package com.example.gep.infrastructure.rest.error;

import com.example.gep.application.auth.AuthenticationFailedException;
import com.example.gep.domain.shared.BusinessRuleException;
import com.example.gep.domain.shared.ConcurrentModificationException;
import com.example.gep.domain.shared.DomainException;
import com.example.gep.domain.shared.DuplicateResourceException;
import com.example.gep.domain.shared.ResourceInUseException;
import com.example.gep.domain.shared.ResourceNotFoundException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Translates exceptions into RFC 9457 {@link ProblemDetail} responses.
 *
 * <p>Every response has a {@code code} property: a stable identifier the frontend translates.
 * Extending {@link ResponseEntityExceptionHandler} gives ProblemDetail responses for all the
 * standard Spring MVC exceptions (malformed JSON, missing parameters, 405...) for free.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    public static final String CODE = "code";
    public static final String ERRORS = "errors";

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** One invalid field of a request body. */
    public record FieldViolation(String field, String code, String message) {
    }

    @ExceptionHandler(AuthenticationFailedException.class)
    ProblemDetail handleAuthenticationFailed(AuthenticationFailedException ex) {
        return problem(HttpStatus.UNAUTHORIZED, ex);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    ProblemDetail handleNotFound(ResourceNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, ex);
    }

    @ExceptionHandler(DuplicateResourceException.class)
    ProblemDetail handleDuplicate(DuplicateResourceException ex) {
        return problem(HttpStatus.CONFLICT, ex);
    }

    @ExceptionHandler(ConcurrentModificationException.class)
    ProblemDetail handleConcurrentModification(ConcurrentModificationException ex) {
        return problem(HttpStatus.CONFLICT, ex);
    }

    @ExceptionHandler(ResourceInUseException.class)
    ProblemDetail handleInUse(ResourceInUseException ex) {
        return problem(HttpStatus.CONFLICT, ex);
    }

    @ExceptionHandler(BusinessRuleException.class)
    ProblemDetail handleBusinessRule(BusinessRuleException ex) {
        return problem(HttpStatus.UNPROCESSABLE_CONTENT, ex);
    }

    /** Fallback for domain exceptions without a dedicated handler. */
    @ExceptionHandler(DomainException.class)
    ProblemDetail handleDomain(DomainException ex) {
        return problem(HttpStatus.BAD_REQUEST, ex);
    }

    /** Domain invariants checked with {@code IllegalArgumentException} (e.g. invalid value objects). */
    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail handleIllegalArgument(IllegalArgumentException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setProperty(CODE, "INVALID_ARGUMENT");
        return problem;
    }

    /** Two users edited the same aggregate: the second save carries a stale {@code @Version}. */
    @ExceptionHandler(OptimisticLockingFailureException.class)
    ProblemDetail handleOptimisticLock(OptimisticLockingFailureException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "The resource was modified by another user. Reload it and try again.");
        problem.setProperty(CODE, ConcurrentModificationException.CODE);
        return problem;
    }

    /**
     * Constraint violated in the database that the use case didn't check first, e.g. two users
     * creating the same code at the same time: the unique index is the last line of defence.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail handleDataIntegrity(DataIntegrityViolationException ex) {
        log.warn("Data integrity violation: {}", ex.getMostSpecificCause().getMessage());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "The operation conflicts with existing data");
        problem.setProperty(CODE, "DATA_CONFLICT");
        return problem;
    }

    /** Bean Validation errors on {@code @Valid @RequestBody} parameters. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<FieldViolation> violations = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> new FieldViolation(error.getField(), error.getCode(), error.getDefaultMessage()))
                .toList();
        ProblemDetail problem = ex.getBody();
        problem.setDetail("The request contains invalid fields");
        problem.setProperty(CODE, "VALIDATION_FAILED");
        problem.setProperty(ERRORS, violations);
        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    private ProblemDetail problem(HttpStatus status, DomainException ex) {
        log.debug("Domain error {}: {}", ex.getCode(), ex.getMessage());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, ex.getMessage());
        problem.setProperty(CODE, ex.getCode());
        return problem;
    }
}
