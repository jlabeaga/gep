package com.example.gep.domain.project;

import com.example.gep.domain.shared.Code;
import com.example.gep.domain.shared.PageQuery;
import com.example.gep.domain.shared.PageResult;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** Output port for {@link Project}. */
public interface ProjectRepository {

    /** Sort properties: code, name, startDate, endDate. */
    PageResult<Project> search(ProjectSearch search, PageQuery page);

    Optional<Project> findById(Long id);

    List<Project> findAllById(Collection<Long> ids);

    Optional<Project> findByCode(Code code);

    Project save(Project project);
}
