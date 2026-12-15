package com.example.gep.domain.client;

import java.util.List;
import java.util.Optional;

/** Output port for {@link Client}. */
public interface ClientRepository {

    /** All clients ordered by name. */
    List<Client> findAll();

    Optional<Client> findById(Long id);

    Optional<Client> findByTaxId(TaxId taxId);

    Client save(Client client);

    /** @throws com.example.gep.domain.shared.ResourceInUseException if other data references it */
    void deleteById(Long id);
}
