package com.example.gep.domain.catalog;

import com.example.gep.domain.shared.Code;

/** Business sector of a client company (Banking, Health...). */
public final class Sector extends CatalogItem {

    public Sector(Long id, Code code, String name, Long version) {
        super(id, code, name, version);
    }

    public static Sector create(Code code, String name) {
        return new Sector(null, code, name, null);
    }
}
