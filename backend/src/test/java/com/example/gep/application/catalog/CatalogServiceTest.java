package com.example.gep.application.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import com.example.gep.domain.catalog.Department;
import com.example.gep.domain.catalog.DepartmentRepository;
import com.example.gep.domain.shared.Code;
import com.example.gep.domain.shared.ConcurrentModificationException;
import com.example.gep.domain.shared.DuplicateResourceException;
import com.example.gep.domain.shared.ResourceNotFoundException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Tests the shared catalog logic through one concrete catalog. */
@ExtendWith(MockitoExtension.class)
class CatalogServiceTest {

    private static final Department QA = new Department(2L, Code.of("QA"), "Quality", 4L);

    @Mock
    DepartmentRepository repository;

    @InjectMocks
    DepartmentService service;

    @Test
    void create_saves_a_new_department_when_the_code_is_free() {
        given(repository.findByCode(Code.of("DATA"))).willReturn(Optional.empty());
        given(repository.save(any())).willAnswer(invocation -> invocation.getArgument(0));

        Department created = service.create(new CatalogItemCommand("data", "Data & AI"));

        assertThat(created.getCode().value()).isEqualTo("DATA");
        assertThat(created.getName()).isEqualTo("Data & AI");
    }

    @Test
    void create_fails_when_the_code_is_already_used() {
        given(repository.findByCode(Code.of("QA"))).willReturn(Optional.of(QA));

        assertThatThrownBy(() -> service.create(new CatalogItemCommand("qa", "Testing")))
                .isInstanceOf(DuplicateResourceException.class)
                .extracting("code").isEqualTo(CatalogService.CODE_DUPLICATED);
        then(repository).should(never()).save(any());
    }

    @Test
    void update_may_keep_its_own_code() {
        given(repository.findById(2L)).willReturn(Optional.of(QA));
        given(repository.findByCode(Code.of("QA"))).willReturn(Optional.of(QA));
        given(repository.save(any())).willAnswer(invocation -> invocation.getArgument(0));

        Department updated = service.update(2L, new CatalogItemCommand("QA", "Quality Assurance"), 4L);

        assertThat(updated.getName()).isEqualTo("Quality Assurance");
    }

    @Test
    void update_fails_when_the_client_edited_an_old_version() {
        given(repository.findById(2L)).willReturn(Optional.of(new Department(2L, Code.of("QA"), "Quality", 4L)));

        assertThatThrownBy(() -> service.update(2L, new CatalogItemCommand("QA", "Other"), 3L))
                .isInstanceOf(ConcurrentModificationException.class);
        then(repository).should(never()).save(any());
    }

    @Test
    void update_requires_the_version() {
        given(repository.findById(2L)).willReturn(Optional.of(QA));

        assertThatIllegalArgumentException()
                .isThrownBy(() -> service.update(2L, new CatalogItemCommand("QA", "Other"), null));
    }

    @Test
    void delete_fails_for_unknown_ids() {
        given(repository.findById(99L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(99L)).isInstanceOf(ResourceNotFoundException.class);
        then(repository).should(never()).deleteById(any());
    }
}
