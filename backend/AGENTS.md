# Guía del repositorio

## Estructura del proyecto

Backend Java 21 con Spring Boot. El código está en `src/main/java/com/asistenteclinico`, organizado por módulos (`auth`, `paciente`, `doctor`, `appointment`, `assistant`, `security` y `common`). Las pruebas están en `src/test/java`; la configuración está en `src/main/resources/application.yaml` y las migraciones Flyway en `src/main/resources/db/migration` (formato `Vn__descripcion.sql`). `img/` contiene recursos gráficos.

## Contratos y reglas de negocio

Antes de implementar o modificar una función, consulta `README.md` y `Contratos_Rest.md`. Respeta las reglas de negocio, permisos por rol, rutas, formatos de solicitud/respuesta y errores definidos allí. El backend es la autoridad para autenticar, autorizar, validar reglas y persistir cambios; la IA solo puede solicitar operaciones mediante herramientas controladas. Si una tarea requiere cambiar un contrato o una regla, actualiza la documentación correspondiente junto con el código y señala cualquier diferencia entre ambos documentos.

## Desarrollo y comandos

Usa el wrapper Maven desde la raíz del backend:

- `mvnw.cmd test`: compila y ejecuta las pruebas (en Unix: `./mvnw test`).
- `mvnw.cmd package`: genera el artefacto en `target/`.
- `mvnw.cmd spring-boot:run`: inicia la aplicación localmente.

La configuración depende de variables de entorno. Usa `.env.example` o `env.example` como referencia; `docker-compose.yml` describe servicios locales. No incluyas secretos en cambios.

## Estilo y pruebas

Sigue convenciones Java: cuatro espacios, clases `PascalCase`, métodos y campos `camelCase`, y constantes `UPPER_SNAKE_CASE`. Mantén responsabilidades separadas por módulo y capas. No hay formateador ni linter configurado en `pom.xml`; conserva el estilo del código cercano. Nombra las clases de prueba `*Tests.java` y describe el comportamiento probado. Añade o ajusta pruebas para las reglas, permisos y persistencia afectados; no existe un umbral de cobertura configurado.

## Flujo TDD y aprobación

Para cada función nueva o modificada, trabaja una función a la vez y sigue este orden: escribe primero las pruebas que describen el comportamiento esperado; implementa después lo mínimo necesario; ejecuta de nuevo las pruebas sin modificar el código entre la ejecución y la revisión del resultado. Cuando las pruebas estén en verde, presenta el cambio y solicita la aprobación del usuario. Espera su revisión y aprobación antes de iniciar la siguiente función. Si las pruebas fallan, corrige la implementación o las pruebas según corresponda y vuelve a ejecutarlas antes de pedir aprobación.
## Commits y pull requests

El historial contiene principalmente commits de merge y no define un prefijo obligatorio. Usa asuntos breves e imperativos, opcionalmente con ámbito, por ejemplo `appointment: validar expiración de reserva`. En el PR explica el cambio, enlaza el issue relacionado, indica verificaciones realizadas y agrega ejemplos de request/response cuando cambie la API. Describe explícitamente cambios de configuración o migraciones.

## Seguridad y registro de tareas

No registres credenciales ni datos personales sensibles en el repositorio. Documenta las tareas asistidas por IA en `log-ia.md`, incluyendo título, fecha y hora, detalle, prompt del usuario, propuesta, decisión del usuario y resultado logrado.


