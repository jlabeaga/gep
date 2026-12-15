package com.example.gep.infrastructure.persistence.catalog;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "department")
public class DepartmentEntity extends CatalogItemEntity {
}
