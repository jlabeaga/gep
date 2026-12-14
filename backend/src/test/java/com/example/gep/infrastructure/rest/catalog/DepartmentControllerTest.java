package com.example.gep.infrastructure.rest.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import com.example.gep.application.catalog.CatalogItemCommand;
import com.example.gep.application.catalog.DepartmentService;
import com.example.gep.domain.catalog.Department;
import com.example.gep.domain.shared.Code;
import com.example.gep.domain.shared.ConcurrentModificationException;
import com.example.gep.domain.shared.ResourceInUseException;
import com.example.gep.support.RestAdapterTest;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/** The three catalog controllers are identical; this test covers the pattern through one of them. */
@RestAdapterTest(DepartmentController.class)
@Import(CatalogRestMapperImpl.class)
class DepartmentControllerTest {

    private static final Department DEV = new Department(1L, Code.of("DEV"), "Development", 2L);

    @Autowired
    MockMvcTester mvc;

    @MockitoBean
    DepartmentService service;

    @Test
    void any_authenticated_user_lists_the_departments() {
        given(service.list()).willReturn(List.of(DEV));

        assertThat(mvc.get().uri("/api/departments").with(user("EMPLOYEE")))
                .hasStatusOk()
                .bodyJson()
                .isLenientlyEqualTo("""
                        [{"id": 1, "code": "DEV", "name": "Development", "version": 2}]
                        """);
    }

    @Test
    void an_employee_cannot_create_departments() {
        assertThat(mvc.post().uri("/api/departments").with(user("EMPLOYEE"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"code": "DATA", "name": "Data"}
                        """))
                .hasStatus(HttpStatus.FORBIDDEN);
        then(service).should(never()).create(any());
    }

    @Test
    void an_admin_creates_a_department_and_gets_its_location() {
        given(service.create(new CatalogItemCommand("DATA", "Data")))
                .willReturn(new Department(9L, Code.of("DATA"), "Data", 0L));

        assertThat(mvc.post().uri("/api/departments").with(user("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"code": "DATA", "name": "Data"}
                        """))
                .hasStatus(HttpStatus.CREATED)
                .hasHeader("Location", "/api/departments/9");
    }

    @Test
    void invalid_codes_are_rejected_before_reaching_the_use_case() {
        assertThat(mvc.post().uri("/api/departments").with(user("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"code": "with spaces", "name": ""}
                        """))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .bodyJson()
                .hasPathSatisfying("$.errors.length()", value -> value.assertThat().isEqualTo(2));
    }

    @Test
    void a_stale_version_returns_409() {
        given(service.update(eq(1L), any(), eq(1L)))
                .willThrow(new ConcurrentModificationException("Department", 1L));

        assertThat(mvc.put().uri("/api/departments/1").with(user("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"code": "DEV", "name": "Dev", "version": 1}
                        """))
                .hasStatus(HttpStatus.CONFLICT)
                .bodyJson()
                .hasPathSatisfying("$.code", value -> value.assertThat().isEqualTo("CONCURRENT_MODIFICATION"));
    }

    @Test
    void deleting_a_department_in_use_returns_409() {
        willThrow(new ResourceInUseException("Department", 1L)).given(service).delete(1L);

        assertThat(mvc.delete().uri("/api/departments/1").with(user("ADMIN")))
                .hasStatus(HttpStatus.CONFLICT)
                .bodyJson()
                .hasPathSatisfying("$.code", value -> value.assertThat().isEqualTo("RESOURCE_IN_USE"));
    }

    /** A JWT with the given role; roles below it come from the role hierarchy, as in production. */
    private static JwtRequestPostProcessor user(String role) {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }
}
