package com.example.gep.domain.user;

import com.example.gep.domain.shared.Email;
import java.util.Optional;

/**
 * Output port: how the domain stores and finds user accounts.
 *
 * <p>Declared in the domain, implemented by an adapter in {@code infrastructure.persistence}.
 * The dependency points inwards: JPA depends on the domain, never the other way round.
 */
public interface UserAccountRepository {

    Optional<UserAccount> findById(Long id);

    Optional<UserAccount> findByEmail(Email email);

    boolean existsByEmail(Email email);

    UserAccount save(UserAccount account);
}
