package com.example.gep.domain.client;

import java.util.Objects;

/**
 * Company that hires projects. It belongs to a business sector.
 *
 * <p>Aggregates reference each other by id ({@code sectorId}), not by object: each aggregate is
 * loaded and saved on its own, which keeps transactions small and boundaries explicit.
 */
public class Client {

    public static final int MAX_NAME_LENGTH = 150;

    private final Long id;
    private String name;
    private TaxId taxId;
    private Long sectorId;
    private final Long version;

    public Client(Long id, String name, TaxId taxId, Long sectorId, Long version) {
        this.id = id;
        this.name = validName(name);
        this.taxId = Objects.requireNonNull(taxId, "taxId");
        this.sectorId = Objects.requireNonNull(sectorId, "sectorId");
        this.version = version;
    }

    public static Client create(String name, TaxId taxId, Long sectorId) {
        return new Client(null, name, taxId, sectorId, null);
    }

    public void update(String newName, TaxId newTaxId, Long newSectorId) {
        this.name = validName(newName);
        this.taxId = Objects.requireNonNull(newTaxId, "taxId");
        this.sectorId = Objects.requireNonNull(newSectorId, "sectorId");
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public TaxId getTaxId() {
        return taxId;
    }

    public Long getSectorId() {
        return sectorId;
    }

    public Long getVersion() {
        return version;
    }

    private static String validName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        String trimmed = name.trim();
        if (trimmed.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("Name is longer than " + MAX_NAME_LENGTH + " characters");
        }
        return trimmed;
    }
}
