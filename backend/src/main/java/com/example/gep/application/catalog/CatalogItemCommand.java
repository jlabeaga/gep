package com.example.gep.application.catalog;

/** Input to create or update a catalog entry. */
public record CatalogItemCommand(String code, String name) {
}
