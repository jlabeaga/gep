package com.example.gep.infrastructure.rest.employee;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import com.example.gep.application.employee.EmployeeService;
import com.example.gep.application.employee.EmployeeService.EmployeeView;
import com.example.gep.domain.employee.Employee;
import com.example.gep.domain.employee.Employee.EmployeeProfile;
import com.example.gep.domain.employee.EmployeeSearch;
import com.example.gep.domain.employee.JobRole;
import com.example.gep.domain.employee.NationalId;
import com.example.gep.domain.shared.Email;
import com.example.gep.domain.shared.PageQuery;
import com.example.gep.domain.shared.PageQuery.SortDirection;
import com.example.gep.domain.shared.PageResult;
import com.example.gep.support.RestAdapterTest;
import java.math.BigDecimal;
import java.time.LocalDate;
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

@RestAdapterTest(EmployeeController.class)
@Import(EmployeeRestMapperImpl.class)
class EmployeeControllerTest {

    private static final EmployeeView ANA = new EmployeeView(new Employee(7L,
            new EmployeeProfile("Ana", "Pérez", NationalId.of("12345678Z"), Email.of("ana@gep.example"),
                    JobRole.QA_SENIOR, 2L, new BigDecimal("33.5"), LocalDate.of(2024, 1, 15)),
            true, null, 3L), "Quality Assurance");

    @Autowired
    MockMvcTester mvc;

    @MockitoBean
    EmployeeService service;

    @Test
    void search_translates_the_query_parameters_and_flattens_the_response() {
        given(service.search(new EmployeeSearch("ana", 2L, true), new PageQuery(1, 5, "hireDate", SortDirection.DESC)))
                .willReturn(new PageResult<>(List.of(ANA), 1, 5, 6));

        assertThat(mvc.get().uri("/api/employees?search=ana&departmentId=2&active=true&page=1&size=5"
                        + "&sort=hireDate&direction=DESC")
                .with(user("MANAGER")))
                .hasStatusOk()
                .bodyJson()
                .isLenientlyEqualTo("""
                        {
                          "page": 1, "size": 5, "totalElements": 6, "totalPages": 2,
                          "content": [{
                            "id": 7, "fullName": "Ana Pérez", "nationalId": "12345678Z", "email": "ana@gep.example",
                            "jobRole": "QA_SENIOR", "departmentName": "Quality Assurance", "hourlyCost": 33.50,
                            "hireDate": "2024-01-15", "active": true, "version": 3
                          }]
                        }
                        """);
    }

    @Test
    void employees_cannot_search_employees() {
        assertThat(mvc.get().uri("/api/employees").with(user("EMPLOYEE"))).hasStatus(HttpStatus.FORBIDDEN);
        then(service).should(never()).search(any(), any());
    }

    @Test
    void the_request_is_validated() {
        assertThat(mvc.post().uri("/api/employees").with(user("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"firstName": "", "lastName": "Pérez", "nationalId": "12345678Z", "email": "no-email",
                         "jobRole": "PM", "departmentId": 1, "hourlyCost": 12.345, "hireDate": "2024-01-15"}
                        """))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .bodyJson()
                .extractingPath("$.errors[*].field")
                .asArray()
                .containsExactlyInAnyOrder("firstName", "email", "hourlyCost");
    }

    @Test
    void unknown_job_roles_are_a_bad_request() {
        assertThat(mvc.post().uri("/api/employees").with(user("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"firstName": "Ana", "lastName": "Pérez", "nationalId": "12345678Z", "email": "a@gep.example",
                         "jobRole": "CEO", "departmentId": 1, "hourlyCost": 12, "hireDate": "2024-01-15"}
                        """))
                .hasStatus(HttpStatus.BAD_REQUEST);
    }

    @Test
    void checks_email_availability_excluding_the_edited_employee() {
        given(service.isEmailAvailable("ana@gep.example", 7L)).willReturn(true);

        assertThat(mvc.get().uri("/api/employees/email-availability?email=ana@gep.example&excludeId=7")
                .with(user("ADMIN")))
                .hasStatusOk()
                .bodyJson()
                .isLenientlyEqualTo("""
                        {"available": true}
                        """);
    }

    private static JwtRequestPostProcessor user(String role) {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }
}
