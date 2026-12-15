package com.example.gep.domain.catalog;

import com.example.gep.domain.shared.Code;
import java.util.List;
import java.util.Optional;

/** Common output port of the code + name catalogs. Each catalog has its own sub-interface. */
public interface CatalogRepository<T extends CatalogItem> {

    /** All entries ordered by name (catalogs are small: no pagination). */
    List<T> findAll();

    Optional<T> findById(Long id);

    Optional<T> findByCode(Code code);

    T save(T item);

    /** @throws com.example.gep.domain.shared.ResourceInUseException if other data references it */
    void deleteById(Long id);
}
