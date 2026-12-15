package com.example.gep.infrastructure.persistence.catalog;

import com.example.gep.domain.catalog.CatalogItem;
import com.example.gep.domain.catalog.CatalogRepository;
import com.example.gep.domain.shared.Code;
import com.example.gep.domain.shared.ResourceInUseException;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import org.springframework.dao.DataIntegrityViolationException;

/** Generic adapter of the catalog ports; each catalog passes its repository and mapping functions. */
abstract class CatalogPersistenceAdapter<D extends CatalogItem, E extends CatalogItemEntity>
        implements CatalogRepository<D> {

    private final CatalogJpaRepository<E> repository;
    private final Function<E, D> toDomain;
    private final Function<D, E> toEntity;
    private final String resourceName;

    protected CatalogPersistenceAdapter(CatalogJpaRepository<E> repository, Function<E, D> toDomain,
            Function<D, E> toEntity, String resourceName) {
        this.repository = repository;
        this.toDomain = toDomain;
        this.toEntity = toEntity;
        this.resourceName = resourceName;
    }

    @Override
    public List<D> findAll() {
        return repository.findAllByOrderByNameAsc().stream().map(toDomain).toList();
    }

    @Override
    public Optional<D> findById(Long id) {
        return repository.findById(id).map(toDomain);
    }

    @Override
    public Optional<D> findByCode(Code code) {
        return repository.findByCode(code.value()).map(toDomain);
    }

    @Override
    public D save(D item) {
        return toDomain.apply(repository.saveAndFlush(toEntity.apply(item)));
    }

    @Override
    public void deleteById(Long id) {
        try {
            repository.deleteById(id);
            // Flush now so the foreign key violation is raised here, not at commit time
            repository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ResourceInUseException(resourceName, id);
        }
    }
}
