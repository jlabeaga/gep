package com.example.gep.infrastructure.persistence.catalog;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "sector")
public class SectorEntity extends CatalogItemEntity {
}
