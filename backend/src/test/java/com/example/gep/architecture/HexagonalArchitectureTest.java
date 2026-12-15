package com.example.gep.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/**
 * Executable version of the architecture rules: the build fails if a dependency points the wrong way.
 *
 * <pre>
 *   infrastructure ──► application ──► domain
 * </pre>
 */
@AnalyzeClasses(packages = "com.example.gep", importOptions = ImportOption.DoNotIncludeTests.class)
class HexagonalArchitectureTest {

    private static final String DOMAIN = "com.example.gep.domain..";
    private static final String APPLICATION = "com.example.gep.application..";
    private static final String INFRASTRUCTURE = "com.example.gep.infrastructure..";

    @ArchTest
    static final ArchRule layers_are_respected = layeredArchitecture()
            .consideringOnlyDependenciesInLayers()
            .withOptionalLayers(true)
            .layer("Domain").definedBy(DOMAIN)
            .layer("Application").definedBy(APPLICATION)
            .layer("Infrastructure").definedBy(INFRASTRUCTURE)
            .whereLayer("Infrastructure").mayNotBeAccessedByAnyLayer()
            .whereLayer("Application").mayOnlyBeAccessedByLayers("Infrastructure")
            .whereLayer("Domain").mayOnlyBeAccessedByLayers("Application", "Infrastructure");

    @ArchTest
    static final ArchRule domain_is_framework_free = noClasses()
            .that().resideInAPackage(DOMAIN)
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework..", "jakarta.persistence..", "jakarta.validation..",
                    "org.hibernate..", "tools.jackson..", "com.fasterxml.jackson..")
            .allowEmptyShould(true)
            .because("the domain model must not depend on frameworks");

    @ArchTest
    static final ArchRule application_does_not_know_web_or_jpa = noClasses()
            .that().resideInAPackage(APPLICATION)
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework.web..", "org.springframework.data..", "jakarta.persistence..",
                    "jakarta.servlet..")
            .allowEmptyShould(true)
            .because("use cases are independent of delivery and persistence technologies");

    @ArchTest
    static final ArchRule rest_adapters_do_not_use_persistence = noClasses()
            .that().resideInAPackage("com.example.gep.infrastructure.rest..")
            .should().dependOnClassesThat().resideInAPackage("com.example.gep.infrastructure.persistence..")
            .allowEmptyShould(true)
            .because("controllers talk to use cases, never to repositories");
}
