package com.example.gep.infrastructure.persistence.user;

import com.example.gep.domain.shared.Email;
import com.example.gep.domain.user.UserAccount;
import com.example.gep.domain.user.UserAccountRepository;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * Adapter implementing the domain port {@link UserAccountRepository} with Spring Data JPA.
 */
@Component
class UserAccountPersistenceAdapter implements UserAccountRepository {

    private final UserAccountJpaRepository repository;
    private final UserAccountEntityMapper mapper;

    UserAccountPersistenceAdapter(UserAccountJpaRepository repository, UserAccountEntityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Optional<UserAccount> findById(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<UserAccount> findByEmail(Email email) {
        return repository.findByEmail(email.value()).map(mapper::toDomain);
    }

    @Override
    public boolean existsByEmail(Email email) {
        return repository.existsByEmail(email.value());
    }

    @Override
    public UserAccount save(UserAccount account) {
        // saveAndFlush so that constraint and optimistic lock errors surface here, inside the use case
        return mapper.toDomain(repository.saveAndFlush(mapper.toEntity(account)));
    }
}
