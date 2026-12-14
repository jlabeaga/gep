package com.example.gep.application.catalog;

import com.example.gep.domain.catalog.CatalogItem;
import com.example.gep.domain.catalog.CatalogRepository;
import com.example.gep.domain.shared.Code;
import com.example.gep.domain.shared.ConcurrentModificationException;
import com.example.gep.domain.shared.DuplicateResourceException;
import com.example.gep.domain.shared.ResourceNotFoundException;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

/**
 * CRUD use cases shared by the code + name catalogs (template method pattern: subclasses only say
 * how to create a new entry). {@code @Transactional} is inherited by the concrete services.
 */
@Transactional
public abstract class CatalogService<T extends CatalogItem> {

    public static final String CODE_DUPLICATED = "CODE_DUPLICATED";

    private final CatalogRepository<T> repository;
    private final String resourceName;

    protected CatalogService(CatalogRepository<T> repository, String resourceName) {
        this.repository = repository;
        this.resourceName = resourceName;
    }

    /** Factory of a new, unsaved entry. */
    protected abstract T newItem(Code code, String name);

    @Transactional(readOnly = true)
    public List<T> list() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public T get(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException(resourceName, id));
    }

    public T create(CatalogItemCommand command) {
        Code code = Code.of(command.code());
        ensureCodeIsFree(code, null);
        return repository.save(newItem(code, command.name()));
    }

    public T update(Long id, CatalogItemCommand command, Long expectedVersion) {
        T item = get(id);
        ConcurrentModificationException.check(resourceName, id, item.getVersion(), expectedVersion);
        Code code = Code.of(command.code());
        ensureCodeIsFree(code, id);
        item.update(code, command.name());
        return repository.save(item);
    }

    /** Fails with {@code ResourceInUseException} (HTTP 409) if other data still references the entry. */
    public void delete(Long id) {
        get(id);
        repository.deleteById(id);
    }

    private void ensureCodeIsFree(Code code, Long ownId) {
        repository.findByCode(code)
                .filter(existing -> !existing.getId().equals(ownId))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException(CODE_DUPLICATED,
                            resourceName + " code " + code + " is already used");
                });
    }
}
