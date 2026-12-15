package com.example.gep.application.catalog;

import com.example.gep.domain.catalog.Sector;
import com.example.gep.domain.catalog.SectorRepository;
import com.example.gep.domain.shared.Code;
import org.springframework.stereotype.Service;

/** Use cases of the {@link Sector} catalog. */
@Service
public class SectorService extends CatalogService<Sector> {

    public SectorService(SectorRepository repository) {
        super(repository, "Sector");
    }

    @Override
    protected Sector newItem(Code code, String name) {
        return Sector.create(code, name);
    }
}
