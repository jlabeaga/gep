package com.example.gep.infrastructure.persistence.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.gep.domain.catalog.Department;
import com.example.gep.domain.catalog.Sector;
import com.example.gep.domain.shared.Code;
import com.example.gep.domain.shared.ResourceInUseException;
import com.example.gep.support.PersistenceAdapterTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

/** Runs against the Flyway-migrated PostgreSQL database, including the seed data. */
@PersistenceAdapterTest
@Import({
    DepartmentPersistenceAdapter.class, DepartmentEntityMapperImpl.class,
    SectorPersistenceAdapter.class, SectorEntityMapperImpl.class
})
class CatalogPersistenceAdapterTest {

    @Autowired
    DepartmentPersistenceAdapter departments;

    @Autowired
    SectorPersistenceAdapter sectors;

    @Test
    void lists_the_seeded_departments_ordered_by_name() {
        assertThat(departments.findAll())
                .extracting(Department::getName)
                .isSorted()
                .contains("Software Development", "Quality Assurance");
    }

    @Test
    void finds_by_code() {
        assertThat(sectors.findByCode(Code.of("HEALTH")))
                .hasValueSatisfying(sector -> assertThat(sector.getName()).isEqualTo("Healthcare"));
    }

    @Test
    void saves_updates_and_deletes_an_entry() {
        Department created = departments.save(Department.create(Code.of("DATA"), "Data"));
        assertThat(created.getId()).isNotNull();
        assertThat(created.getVersion()).isZero();

        created.update(Code.of("DATA"), "Data & AI");
        Department updated = departments.save(created);
        assertThat(updated.getVersion()).isEqualTo(1L);

        departments.deleteById(updated.getId());
        assertThat(departments.findById(updated.getId())).isEmpty();
    }

    @Test
    void a_sector_with_clients_cannot_be_deleted() {
        Sector banking = sectors.findByCode(Code.of("BANKING")).orElseThrow();

        assertThatThrownBy(() -> sectors.deleteById(banking.getId()))
                .isInstanceOf(ResourceInUseException.class)
                .extracting("code").isEqualTo(ResourceInUseException.CODE);
    }
}
