package com.example.gep.infrastructure.persistence;

import com.example.gep.domain.client.TaxId;
import com.example.gep.domain.shared.Code;
import com.example.gep.domain.shared.Email;

/**
 * Value object ↔ column conversions shared by the MapStruct mappers. A mapper that extends this
 * interface gets them automatically: MapStruct picks any method with matching types.
 */
public interface PersistenceValueMappers {

    default Code toCode(String value) {
        return value == null ? null : Code.of(value);
    }

    default String fromCode(Code code) {
        return code == null ? null : code.value();
    }

    default Email toEmail(String value) {
        return value == null ? null : Email.of(value);
    }

    default String fromEmail(Email email) {
        return email == null ? null : email.value();
    }

    default TaxId toTaxId(String value) {
        return value == null ? null : TaxId.of(value);
    }

    default String fromTaxId(TaxId taxId) {
        return taxId == null ? null : taxId.value();
    }
}
