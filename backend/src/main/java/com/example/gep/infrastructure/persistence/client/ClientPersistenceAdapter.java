package com.example.gep.infrastructure.persistence.client;

import com.example.gep.domain.client.Client;
import com.example.gep.domain.client.ClientRepository;
import com.example.gep.domain.client.TaxId;
import com.example.gep.domain.shared.ResourceInUseException;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

@Component
class ClientPersistenceAdapter implements ClientRepository {

    private final ClientJpaRepository repository;
    private final ClientEntityMapper mapper;

    ClientPersistenceAdapter(ClientJpaRepository repository, ClientEntityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<Client> findAll() {
        return repository.findAllByOrderByNameAsc().stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Client> findById(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Client> findByTaxId(TaxId taxId) {
        return repository.findByTaxId(taxId.value()).map(mapper::toDomain);
    }

    @Override
    public Client save(Client client) {
        return mapper.toDomain(repository.saveAndFlush(mapper.toEntity(client)));
    }

    @Override
    public void deleteById(Long id) {
        try {
            repository.deleteById(id);
            // Flush now so the foreign key violation is raised here, not at commit time
            repository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ResourceInUseException("Client", id);
        }
    }
}
