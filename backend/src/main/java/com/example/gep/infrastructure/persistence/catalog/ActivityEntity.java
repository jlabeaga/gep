package com.example.gep.infrastructure.persistence.catalog;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "activity")
public class ActivityEntity extends CatalogItemEntity {
}
