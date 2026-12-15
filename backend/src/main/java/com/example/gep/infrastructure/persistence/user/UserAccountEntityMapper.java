package com.example.gep.infrastructure.persistence.user;

import com.example.gep.domain.user.UserAccount;
import com.example.gep.infrastructure.persistence.PersistenceValueMappers;
import org.mapstruct.Mapper;

/**
 * MapStruct generates the implementation at compile time (see target/generated-sources).
 *
 * <ul>
 *   <li>Entity → domain: MapStruct calls the {@code UserAccount} constructor, matching parameter names.</li>
 *   <li>Domain → entity: no-args constructor + setters.</li>
 *   <li>{@code Email} ↔ {@code String}: inherited from {@link PersistenceValueMappers}.</li>
 * </ul>
 * With {@code unmappedTargetPolicy=ERROR} (pom.xml) a new field that is not mapped breaks the build.
 * Audit timestamps have no setters, so MapStruct leaves them to Spring Data auditing.
 */
@Mapper
interface UserAccountEntityMapper extends PersistenceValueMappers {

    UserAccount toDomain(UserAccountEntity entity);

    UserAccountEntity toEntity(UserAccount account);

}
