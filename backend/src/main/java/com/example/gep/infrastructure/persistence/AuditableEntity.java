package com.example.gep.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;
import java.time.Instant;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/**
 * Common columns of every table: optimistic locking version and audit timestamps.
 *
 * <ul>
 *   <li>{@link Version}: Hibernate adds {@code where version = ?} to updates and fails if another
 *       transaction changed the row in between (lost update protection).</li>
 *   <li>{@link CreatedDate} / {@link LastModifiedDate}: filled by Spring Data JPA auditing
 *       ({@code @EnableJpaAuditing} in {@code JpaConfig}).</li>
 * </ul>
 *
 * <p>Adapters save entities rebuilt from domain objects (a merge of a detached entity), which do not
 * carry the creation date: {@code updatable = false} keeps the stored value instead of nulling it.
 */
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class AuditableEntity {

    @Version
    private Long version;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
