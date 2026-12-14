# gep
Portal de gestion de empleados y proyectos

# Proyecto completo de aprendizaje de arquitectura y desarrollo de software

# Cararcterísticas técnicas

Este es un proyecto de ejemplo, con objeto de aprender las tecnologías y patrones arquitectonicos:

- Angular 22 con Material Design y tests en vitest.
- SpringBoot 4.1.3 con RestControllers, JPA, Postresql 18.7 y docker-compose. Java 25.
- Hexagonal arquitecture: el proyecto springboot tiene 3 carpetas: domain, application e infrastructure
- Tests con JUnit, Mockito, Assertj, TestContainers

Queremos construir on proyecto Full Stack para mi portfolio.
Todo el código fuente (nombres de varibales, clases, métodos y comentarios) estará en inglés.
La app angular estará en la carpeta "frontend".
La app springboot estará en la carpeta "backend".
El proyecto incluirá pruebas de aceptación y unitarias en backend y pruebas e2e y unitarias en fronted.

El objetivo es que esta aplicación me sirva como un ejemplo de referencia de código fuente, arquitecture, buenas prácticas y referencia futura para consultar ejemplos y code snippets.

# Características funcionales

Construye un Portal de Gestión de Empleados y Proyectos (ERP ligero) que permita:

- Gestionar empleados, cada uno con su rol y su departamento
- Gestionar proyectos, cada uno con su sector y empresa cliente
- Gestionar partes de trabajo: imputación de horas a:
  - proyectos
  - otras actividades, como formación, etc
  - vacaciones
- Reporting de horas totales por proyecto, cliente, departamento.

Más funcionalidades:

• Autenticación y Roles (JWT): Login que devuelve un token desde Spring Security. Angular lo guarda, lo adjunta automáticamente con un HttpInterceptor y bloquea rutas de administrador usando Guards.
• Dashboard y Filtros: Tabla paginada desde Spring Data (Pageable) con buscador en tiempo real usando RxJS (debounceTime + switchMap) para no saturar tu API.
• Formularios Reactivos complejos: Pantalla de alta/edición de empleados con FormGroup, validaciones síncronas (campos obligatorios, formato DNI/email) y una validación asíncrona contra tu backend (ej. comprobar si un email ya existe).
• Gestión de estado con Signals: Usa signal() y computed() en un servicio para mantener sincronizado el usuario logueado y los contadores del dashboard sin recargar la página.
• Cualquier otra cosa que te parezca interesante para aprender funcionalidades de Angular.



