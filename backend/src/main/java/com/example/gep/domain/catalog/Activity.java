package com.example.gep.domain.catalog;

import com.example.gep.domain.shared.Code;

/** Non-project work employees can log hours to (training, internal meetings...). */
public final class Activity extends CatalogItem {

    public Activity(Long id, Code code, String name, Long version) {
        super(id, code, name, version);
    }

    public static Activity create(Code code, String name) {
        return new Activity(null, code, name, null);
    }
}
