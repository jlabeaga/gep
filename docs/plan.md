# GEP: plan aprobado

## Modelo y reglas
- JobRole como enum: DEV_JUNIOR, DEV_SENIOR, QA_JUNIOR, QA_SENIOR, ANALYST, SCRUM_MASTER, TEAM_LEADER, PM.
- Employee tiene `hourlyCost`. ProjectRate guarda una tarifa por hora para cada combinación proyecto + JobRole.
- Sector pertenece a Client. Project → Client. Solo se imputa a proyectos asignados (ProjectAssignment).
- Parte semanal (Timesheet) con entradas PROJECT / ACTIVITY / VACATION. Vacaciones sin saldo.
- Reglas: horas en múltiplos de 0,5; máximo 12 h/día; proyecto activo y asignado en esa fecha.
- Workflow: DRAFT → SUBMITTED → APPROVED → INVOICED. Rechazo: SUBMITTED → REJECTED y APPROVED → REJECTED. Reenvío: REJECTED → SUBMITTED.
- El empleado edita en DRAFT/REJECTED y envía (DRAFT/REJECTED → SUBMITTED).
- El manager aprueba (SUBMITTED → APPROVED), factura (APPROVED → INVOICED) y rechaza (desde SUBMITTED o APPROVED).
- INVOICED es final: nadie puede modificarlo.
- Snapshot al aprobar: cada línea de proyecto guarda la tarifa (proyecto + JobRole del empleado) y el coste por hora vigentes.
- Los informes usan el snapshot, así el histórico no cambia aunque luego cambien tarifas, costes o el JobRole del empleado.
- Si el parte se rechaza y se vuelve a aprobar, el snapshot se recalcula. En INVOICED queda congelado.
- No se puede aprobar un parte si el proyecto no tiene tarifa para el JobRole del empleado.

## Seguridad
- Roles ADMIN > MANAGER > EMPLOYEE (jerarquía). El manager gestiona los partes de todos los empleados.
- Solo access token JWT (8 h) guardado en localStorage, enviado con un HttpInterceptor. Rutas protegidas con guards.

## Informes
- Horas por proyecto / cliente / departamento entre dos fechas.
- Rentabilidad por proyecto (fecha inicial – final): horas, facturable, ya facturado (INVOICED), coste, beneficio y margen.
- Dashboard con contadores (signals).

## Angular: funcionalidades base y extras aprobados
- Login con JWT y AuthStore con signal()/computed().
- Tabla paginada de empleados con búsqueda RxJS (debounceTime + switchMap).
- Formulario de empleado con FormGroup tipado, validadores de DNI/email y validador asíncrono de email.
- Parte semanal en grid (filas = proyectos/actividades, columnas = días) con FormArray dinámico y totales con computed().
- ControlValueAccessor propio: autocomplete reutilizable de empleados/proyectos.
- Guard CanDeactivate para cambios sin guardar. Directiva estructural *hasRole.
- withComponentInputBinding: los parámetros de ruta llegan como inputs del componente.
- httpResource/resource para lecturas simples y RxJS para la búsqueda (comparados en notas).
- Interceptor de loading con barra de progreso global e interceptor de errores con MatSnackBar.
- Tema Material 3 con modo oscuro conmutado por signal. Layout responsive con BreakpointObserver.
- Gráficos (Chart.js envuelto en un componente propio) en dashboard e informes. Exportación a CSV.
- Tarifas por JobRole como tabla editable dentro del formulario de proyecto.

## Técnico
- Paquete com.example.gep. Hexagonal verificada con ArchUnit. MapStruct.
- Sin perfil dev: los datos de ejemplo van en las migraciones Flyway y se cargan siempre.
- Tests de backend: unitarios, @WebMvcTest, @DataJpaTest + Testcontainers, aceptación con Cucumber/Gherkin.
- OpenAPI exportado a api/openapi.json (un test lo mantiene al día) → cliente Angular generado con openapi-generator.
- i18n con @angular/localize (inglés + español, una build por idioma).
- Tests de frontend con Vitest y e2e con Playwright.
- CI en GitHub Actions y docker compose de la app completa (backend + nginx).
- Documentación del repo (plan, ADRs) en inglés, por coherencia con el código.

## Fases (una rama + PR por fase, apiladas; tú mergeas)
- 0: esqueleto, compose, ArchUnit, Cucumber, i18n, pipeline OpenAPI, CI, tema y layout responsive.
- 1: seguridad, login, AuthStore, interceptores (auth, errores, loading), guards, *hasRole.
- 2: catálogos (departamentos, sectores, clientes, actividades) con httpResource.
- 3: empleados (tabla con búsqueda RxJS, formulario complejo, CanDeactivate).
- 4: proyectos, tarifas, asignaciones y autocomplete con ControlValueAccessor.
- 5: grid del parte semanal y workflow.
- 6: informes, rentabilidad, dashboard, gráficos y CSV.
- 7: e2e completos, Docker y documentación final.

