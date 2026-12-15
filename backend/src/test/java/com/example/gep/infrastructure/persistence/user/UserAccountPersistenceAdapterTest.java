package com.example.gep.infrastructure.persistence.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.gep.domain.shared.Email;
import com.example.gep.domain.user.SecurityRole;
import com.example.gep.domain.user.UserAccount;
import com.example.gep.support.PersistenceAdapterTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;

@PersistenceAdapterTest
@Import({ UserAccountPersistenceAdapter.class, UserAccountEntityMapperImpl.class })
class UserAccountPersistenceAdapterTest {

    @Autowired
    UserAccountPersistenceAdapter adapter;

    @Test
    void finds_the_seeded_demo_users_by_email() {
        assertThat(adapter.findByEmail(Email.of("admin@gep.example")))
                .hasValueSatisfying(admin -> assertThat(admin.getRole()).isEqualTo(SecurityRole.ADMIN));
        assertThat(adapter.existsByEmail(Email.of("nobody@gep.example"))).isFalse();
    }

    @Test
    void saves_and_reloads_an_account() {
        UserAccount saved = adapter.save(
                UserAccount.create(Email.of("new@gep.example"), "hash", SecurityRole.EMPLOYEE, "New User"));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getVersion()).isZero();
        assertThat(adapter.findById(saved.getId()))
                .hasValueSatisfying(found -> assertThat(found.getDisplayName()).isEqualTo("New User"));
    }

    @Test
    void increments_the_version_on_update_and_rejects_stale_copies() {
        UserAccount saved = adapter.save(
                UserAccount.create(Email.of("lock@gep.example"), "hash", SecurityRole.EMPLOYEE, "Lock"));
        UserAccount stale = adapter.findById(saved.getId()).orElseThrow();

        saved.rename("First update");
        UserAccount updated = adapter.save(saved);

        assertThat(updated.getVersion()).isEqualTo(1L);
        stale.rename("Concurrent update");
        assertThatThrownBy(() -> adapter.save(stale)).isInstanceOf(OptimisticLockingFailureException.class);
    }

    @Test
    void the_database_enforces_unique_emails() {
        UserAccount duplicate = UserAccount.create(Email.of("admin@gep.example"), "hash", SecurityRole.ADMIN, "Dup");

        assertThatThrownBy(() -> adapter.save(duplicate)).isInstanceOf(DataIntegrityViolationException.class);
    }
}
