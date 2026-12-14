package com.example.gep.infrastructure.persistence.employee;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/** {@link JpaSpecificationExecutor} adds {@code findAll(Specification, Pageable)} for dynamic queries. */
interface EmployeeJpaRepository extends JpaRepository<EmployeeEntity, Long>, JpaSpecificationExecutor<EmployeeEntity> {

    Optional<EmployeeEntity> findByUserAccountId(Long userAccountId);

    Optional<EmployeeEntity> findByEmail(String email);

    Optional<EmployeeEntity> findByNationalId(String nationalId);
}
