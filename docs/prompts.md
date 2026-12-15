# Prompts usados

## Prompt 1

Quiero aprender desarrollo fullstack en angular 22 + springboot 4. Ya tengo bastante conocimiento de sprinboot y un nivel muy básico de angular. Me gustaría que generases un Portal de gestión de empleados y proyectos (gep) tal y como está descrita en CLAUDE.md.

El objetivo es que esta aplicación me sirva como un ejemplo de referencia de código fuente, arquitecture, buenas prácticas y referencia futura para consultar ejemplos y code snippets.

Antes de empezar, pregútname todo aquello que no tengas claro.

Antes de comoenzar con la implementación, describe en detalle qué es lo que vas a construir y por qué. Ve por pasos para que pueda responderte qué falta o sobra o quiero que construyas de otra manera.

### Continuación después de Prompt 1

- Olvida la restriccion de los 15 minutos, puedes continuar hasta que termines tu tarea.
- JobRole values = DEV_JUNIOR, DEV_SENIOR, QA_JUNIOR, QA_SENIOR, ANALYST, SCRUM_MASTER, TEAM_LEADER, PM
- Tarifas: para cada projecto+role hay un precio por hora. Incluye las tarifas para poder calcular los totales a facturar al cliente en el reporting.
- También incluye para cada empleado, su coste por hora, para poder calcular beneficios en el reporting.
- Elimina el perfil dev y mete los datos de ejemplo directamente en producción.

### Respuesta a las preguntas:

1. Idioma de la interfaz: el código irá en inglés, pero ¿los textos visibles? [español] · inglés · i18n con los dos (es un buen tema de aprendizaje, pero añade trabajo).
Respuesta:
i18n (inglés y español)

2. Workflow de aprobación de partes (borrador → enviado → aprobado/rechazado por el MANAGER): [sí] · no (sin workflow, el rol MANAGER solo ve informes).
Respuesta:
Worklow: borrador -> enviado -> aprobado/rechazado -> facturado
   - el empleado puede modificar un parte si está en borrador o rechazado
   - el manager puede pasar un parte:
     - de enviado a aprobado
     - de aprobado a facturado)
     - de aprobado a rechazado)
   - una vez facturado, el parte no se puede modificar por nadie

3. ¿Solo se imputa a proyectos asignados? [sí, con ProjectAssignment] · a cualquier proyecto activo.
Respuesta:
Solo se puede imputar a proyectos asignados

4. Vacaciones: [imputación de días con saldo anual de 22] · solo imputación de horas tipo VACATION, sin saldo.
Respuesta:
Tipo VACATION, sin saldo

5. El sector, ¿va en el proyecto o en el cliente? CLAUDE.md dice "proyecto con su sector". [en el proyecto] · en el cliente.
Respuesta:
El sector va en el cliente

6. Guardado del token: [access token de corta duración + refresh token en cookie httpOnly]. Es más seguro y realista, pero tiene más piezas. La alternativa es solo access token en localStorage: más simple, y documentaría el riesgo de XSS.
Respuesta:
Solo access token

7. Pruebas de aceptación del backend: [JUnit + RestTestClient con estilo given/when/then] · Cucumber con Gherkin.
Respuesta:
Cucumber con Gherkin

8. Mapeos: [MapStruct] · mappers manuales (más explícitos para aprender, pero con más boilerplate).
Respuesta:
MapStruct

9. E2E: [Playwright] · Cypress.
Respuesta:
Playwright
10. Cliente HTTP en Angular: [servicios escritos a mano] · generados desde OpenAPI.
Respuesta:
generados desde OpenAPI

11. Gestión de estado: [servicios con signals puros, como pide CLAUDE.md] · añadir NgRx SignalStore en algún módulo para comparar.
Respuesta:
signals puros

12. Paquete Java: [com.jlabeaga.gep] · otro.
Respuesta:
com.example.gep

13. Git: [una rama y un PR por fase, que tú revisas y mergeas] · commits directos en main.
Respuesta:
rama + PR por fase

14. CI en GitHub Actions y Docker de la app completa: [sí a ambos] · no.
Respuesta:
sí a ambos

15. ¿Algo que sobre? Por ejemplo, gráficos, exportación CSV, modo oscuro o pgAdmin.
Respuesta:
Añadimos un report que muestre el total facturado al cliente y el beneficio (facturado menos coste de empleados) por cada proyecto para un determinado período de tiempo (fecha inicial - fecha final)

Sí a todos los extras que has propuesto para aprender más Angular:
- Parte de horas semanal en forma de grid (filas = proyectos/actividades, columnas = días). Usa FormArray dinámico y totales calculados con computed(). Es el formulario más interesante del proyecto.
- ControlValueAccessor propio: un autocomplete de empleados o proyectos reutilizable dentro de formularios.
- Guard CanDeactivate que avisa si sales con cambios sin guardar.
- Directiva estructural *hasRole para mostrar u ocultar elementos según el rol.
- withComponentInputBinding: los parámetros de ruta llegan como inputs del componente.
- httpResource/resource para lecturas simples, junto a RxJS para la búsqueda. Así ves cuándo conviene cada uno.
- Interceptor de loading con barra de progreso global y interceptor de errores que muestra un MatSnackBar.
- Tema Material 3 con modo oscuro conmutado con signal, y layout responsive con BreakpointObserver.
- Gráficos en el dashboard e informes, y exportación a CSV.
