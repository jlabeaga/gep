package com.example.gep.domain.catalog;

import com.example.gep.domain.shared.Code;

/** Organisational unit an employee belongs to (Development, QA...). Hours are reported by department. */
public final class Department extends CatalogItem {

    public Department(Long id, Code code, String name, Long version) {
        super(id, code, name, version);
    }

    public static Department create(Code code, String name) {
        return new Department(null, code, name, null);
    }
}
