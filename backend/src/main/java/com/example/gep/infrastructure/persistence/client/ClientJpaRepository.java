package com.example.gep.infrastructure.persistence.client;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

interface ClientJpaRepository extends JpaRepository<ClientEntity, Long> {

    List<ClientEntity> findAllByOrderByNameAsc();

    Optional<ClientEntity> findByTaxId(String taxId);
}
