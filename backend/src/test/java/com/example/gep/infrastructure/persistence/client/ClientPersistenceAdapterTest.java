package com.example.gep.infrastructure.persistence.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.gep.domain.client.Client;
import com.example.gep.domain.client.TaxId;
import com.example.gep.support.PersistenceAdapterTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

@PersistenceAdapterTest
@Import({ ClientPersistenceAdapter.class, ClientEntityMapperImpl.class })
class ClientPersistenceAdapterTest {

    @Autowired
    ClientPersistenceAdapter clients;

    @Test
    void finds_a_seeded_client_by_tax_id() {
        assertThat(clients.findByTaxId(TaxId.of("A58102344")))
                .hasValueSatisfying(client -> assertThat(client.getName()).isEqualTo("Banco Atlántico S.A."));
    }

    @Test
    void lists_clients_ordered_by_name() {
        assertThat(clients.findAll()).hasSizeGreaterThanOrEqualTo(10).extracting(Client::getName).isSorted();
    }

    @Test
    void the_database_rejects_a_client_in_an_unknown_sector() {
        Client orphan = Client.create("Orphan S.L.", TaxId.of("B17483959"), 999_999L);

        assertThatThrownBy(() -> clients.save(orphan)).isInstanceOf(DataIntegrityViolationException.class);
    }
}
