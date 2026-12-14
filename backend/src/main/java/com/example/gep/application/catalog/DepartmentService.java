package com.example.gep.application.catalog;

import com.example.gep.domain.catalog.Department;
import com.example.gep.domain.catalog.DepartmentRepository;
import com.example.gep.domain.shared.Code;
import org.springframework.stereotype.Service;

/** Use cases of the {@link Department} catalog. */
@Service
public class DepartmentService extends CatalogService<Department> {

    public DepartmentService(DepartmentRepository repository) {
        super(repository, "Department");
    }

    @Override
    protected Department newItem(Code code, String name) {
        return Department.create(code, name);
    }
}
