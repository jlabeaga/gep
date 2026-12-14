package com.example.gep.infrastructure.persistence.catalog;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

/**
 * Query methods shared by the catalog repositories. {@code @NoRepositoryBean}: Spring Data doesn't
 * create a bean for this interface, only for its concrete sub-interfaces.
 */
@NoRepositoryBean
interface CatalogJpaRepository<E extends CatalogItemEntity> extends JpaRepository<E, Long> {

    List<E> findAllByOrderByNameAsc();

    Optional<E> findByCode(String code);
}
