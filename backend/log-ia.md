# Registro de tareas asistidas por IA

Registra cada tarea con la plantilla siguiente. Usa fecha y hora local con zona horaria; evita incluir credenciales, tokens o datos personales sensibles.

## Plantilla

### [Título de la tarea]
- **Fecha y hora:** AAAA-MM-DD HH:mm (zona horaria)
- **Detalle de la tarea:** Qué se solicitó y su alcance.
- **Instrucción o prompt del usuario:** Resumen fiel o texto de la instrucción.
- **Propuesta:** Enfoque sugerido por el asistente.
- **Decisión del usuario:** Aprobación, ajustes o preferencia expresada; indicar «No aplica» si no hubo decisión explícita.
- **Resultado logrado:** Archivos/cambios realizados y verificaciones ejecutadas.

## Registro

### Tarea 1: Actualizar la guía del repositorio y crear el registro IA
- **Fecha y hora:** 2026-12-03 08:52 (America/Lima, UTC-05:00)
- **Detalle de la tarea:** Adaptar la guía de contribución para que exija seguir los contratos y reglas de negocio documentados, y crear un registro de tareas asistidas por IA.
- **Instrucción o prompt del usuario:** «responder en español, ajustar en el agents los contratos las reglas de negocio del readme. y tambien crear un archivo log-ia.md dónde se registrará el titulo de la tarea, fecha y hora, detalle de la tarea, instruccion mia o prompt. tu propuesta, mi decision y lo que se logró.»
- **Propuesta:** Escribir la guía en español, declarar `README.md` y `Contratos_Rest.md` como referencias al implementar, y crear `log-ia.md` con plantilla y entrada de esta tarea.
- **Decisión del usuario:** Solicitó los cambios; no pidió una revisión previa.
- **Resultado logrado:** Actualizado `AGENTS.md` con pautas explícitas sobre contratos, reglas de negocio, roles y documentación. Creado `log-ia.md` con la plantilla requerida y este registro.

### Tarea 2: Acordar el flujo TDD para las próximas funciones
- **Fecha y hora:** 2026-12-03 09:33 (America/Lima, UTC-05:00)
- **Detalle de la tarea:** Establecer un proceso de desarrollo iterativo que requiere pruebas antes de implementar, ejecución de pruebas sobre el código final y aprobación del usuario antes de avanzar a otra función.
- **Instrucción o prompt del usuario:** «antes de empezar con la primera tarea del día, si necesitar realizar algun funcion vamos a trabajar con TDD, creas los tests, implementas la funcion, y corres los test nuevamente sin modificar el codigo, vas a solicitar mi aprobacion despues de correr los test en verde. los reviso y pasamos a la siguien funcion con el mismo flujo.»
- **Propuesta:** Añadir el procedimiento al `AGENTS.md` para que se aplique a futuras tareas y registrar el acuerdo.
- **Decisión del usuario:** Solicitó explícitamente ese flujo para trabajar función por función.
- **Resultado logrado:** Añadida la sección «Flujo TDD y aprobación» a `AGENTS.md` y registrada esta pauta aquí. No se ejecutaron pruebas porque todavía no se ha iniciado una tarea de implementación.

### Tarea 3: Usuarios, JWT y Spring Security — autorización base por roles
- **Fecha y hora:** 2026-12-03 10:14 (America/Lima, UTC-05:00)
- **Detalle de la tarea:** Implementar y validar la primera unidad de seguridad: rutas administrativas requieren `RECEPCIONISTA`, rutas de autenticación son públicas y las demás requieren autenticación.
- **Instrucción o prompt del usuario:** «Título: Usuarios, JWT y Spring Security. Descripcion: Entidades users y refresh_tokens, JWT de 15 minutos y configuración base de Spring Security con roles. Criterio de aceptación: Un endpoint protegido responde 401 sin token y 403 con rol incorrecto.» Luego indicó: «crea la clase SecurityConfig no te permite inportar en java test porque no existe.»
- **Propuesta:** Empezar por la configuración base de seguridad como primera función revisable, con pruebas para 401 anónimo, 403 para `PACIENTE` y acceso permitido a `RECEPCIONISTA`; dejar entidades y JWT para unidades posteriores bajo aprobación.
- **Decisión del usuario:** Indicó crear `SecurityConfig` para que el test pudiera importarla.
- **Resultado logrado:** Agregados `SecurityConfig` y `SecurityAuthorizationTests`. La prueba enfocada terminó en verde: 3 tests, 0 fallos. El usuario dio su aprobación al solicitar continuar con entidades y JWT. La validación usa usuarios simulados de Spring Security; JWT y persistencia aún no forman parte de esta unidad.

### Tarea 4: Usuarios, JWT y Spring Security — entidades de usuario y refresh token
- **Fecha y hora:** 2026-12-03 10:15 (America/Lima, UTC-05:00)
- **Detalle de la tarea:** Crear las entidades JPA `User` y `RefreshToken` alineadas con las tablas existentes y sus roles; JWT queda para la siguiente unidad, sujeto a aprobación.
- **Instrucción o prompt del usuario:** «vamos con las creación de entidades y jwt, enumerar las tareas de forma autoincremental en log-ia.md» dentro de la tarea «Usuarios, JWT y Spring Security». El usuario indicó también usar las anotaciones Lombok ya disponibles antes de aprobar las entidades.
- **Propuesta:** Implementar primero y probar el mapeo de entidades según `V1__init.sql` y `README.md`; detenerse al pasar los tests en verde para revisión antes de iniciar JWT.
- **Decisión del usuario:** Aprobó avanzar desde la configuración base hacia las entidades y JWT, manteniendo el flujo TDD función por función.
- **Resultado logrado:** `User` y `RefreshToken` usan anotaciones Lombok; `Role` define los roles acordados. Pruebas de mapeo, API de entidades y seguridad en verde (7 tests, 0 fallos). Las pruebas de entidades verifican anotaciones y columnas esperadas, sin conexión real a MySQL. El usuario aprobó las entidades; JWT continúa en la siguiente unidad. Numeración autoincremental aplicada a las tareas registradas.
### Tarea 5: Usuarios, JWT y Spring Security — emisión y validación de access tokens
- **Fecha y hora:** 2026-12-03 11:03 (America/Lima, UTC-05:00)
- **Detalle de la tarea:** Emitir JWT de acceso con duración de 15 minutos, validar Bearer tokens y establecer roles de las claims para autorización.
- **Instrucción o prompt del usuario:** «aprobado» para las entidades; continuar con JWT como siguiente unidad de la tarea «Usuarios, JWT y Spring Security».
- **Propuesta:** Añadir pruebas para duración/claims del token, 401 sin token y 403 al presentar token de `PACIENTE` a una ruta administrativa. Implementar después emisión y validación con Spring Security; detenerse con pruebas verdes para revisión.
- **Decisión del usuario:** Revisó los cambios de JWT y los aprobó el 2026-12-03.
- **Resultado logrado:** Implementados `JwtConfig`, `JwtService` y validación Bearer JWT en Spring Security; `JWT_SECRET` es configuración obligatoria y debe tener al menos 32 bytes. Suite enfocada en verde: 12 tests, 0 fallos. Se verifican vigencia de 900 segundos, claims de usuario y rol, 401 sin token o con firma inválida, 403 con rol `PACIENTE` y acceso de `RECEPCIONISTA`. La unidad fue aprobada por el usuario tras la revisión.
### Tarea 6: Registro y consulta de doctores - entidades
- **Fecha y hora:** 2026-12-04 10:21 (America/Lima, UTC-05:00)
- **Detalle de la tarea:** Iniciar la funcionalidad de registro y listado de doctores con horarios y especialidad, conforme al flujo TDD por unidades revisables.
- **Instrucción o prompt del usuario:** «vamos a realizar la siguiente tarea POST y GET /admin/doctors y GET /doctors, con horarios y especialidad. Validaciones: 08:00 a 18:00 y sin días repetidos. criterio de aceptacion, La recepcionista registra un doctor con su horario y especialidad; el paciente lista solo doctores activos. Crea las entidades, repositorios, services y controller. dentro del paquete doctor.»
- **Propuesta:** Crear primero las entidades JPA `Doctor` y `DoctorSchedule`, alineadas con las tablas existentes, y validar su mapeo antes de avanzar a repositorios y comportamiento de registro/listado.
- **Decisión del usuario:** No aplica; el flujo requiere revisión y aprobación al cerrar cada unidad.
- **Resultado logrado:** Añadidas las entidades `Doctor` y `DoctorSchedule`, los repositorios `DoctorRepository` y `DoctorScheduleRepository`, y `DoctorService` con validaciones de días únicos y horario entre 08:00 y 18:00. Pruebas de mapeo y servicio en verde (4 tests, 0 fallos). La descarga de dependencias requirió acceso a Maven Central. El controlador y los contratos HTTP quedan para la siguiente unidad revisable.


### Tarea 7: Registro y consulta de doctores - excepciones y API REST
- **Fecha y hora:** 2026-12-04 11:01 (America/Lima, UTC-05:00)
- **Detalle de la tarea:** Centralizar las excepciones del módulo doctor y terminar los endpoints administrativos y de consulta de doctores activos.
- **Instrucción o prompt del usuario:** «manejar las excepciones en el paquete exception, luego continuar».
- **Propuesta:** Añadir `doctor.exception` con respuesta `VALIDATION_ERROR` estándar y exponer POST/GET administrativos y GET para pacientes, con cobertura de roles, validaciones y formatos de contrato.
- **Decisión del usuario:** Solicitó centralizar excepciones y continuar con el resto de la tarea.
- **Resultado logrado:** Excepción y handler trasladados a `doctor.exception`; implementados DTO, controller y rutas `/api/v1/admin/doctors` y `/api/v1/doctors`. El registro valida campos, horarios 08:00–18:00 y días no repetidos; el listado de pacientes usa solo doctores activos y el administrativo admite paginación y filtro `active`. Contratos REST actualizados. Pruebas enfocadas en verde: 10 tests, 0 fallos.

### Tarea 8: Function Calling - contrato de herramientas y prompt de sistema v1
- **Fecha y hora:** 2026-12-04 11:56 (America/Lima, UTC-05:00)
- **Detalle de la tarea:** Definir las nueve herramientas de Function Calling y un prompt v1 que respete RN-06 y RN-09, no diagnostique y no anuncie confirmación antes del resultado persistido.
- **Instrucción o prompt del usuario:** «Siguiente tarea: vamos a Definir las 9 herramientas (Function Calling) y el prompt de sistema v1: RN-06, RN-09, sin diagnóstico médico y sin anunciar confirmación antes del resultado. criterio de aceptacion:Definiciones en JSON versionadas en el repositorio.»
- **Propuesta:** Publicar un contrato JSON estricto versionado con las nueve funciones del README, incorporar el prompt de sistema en el mismo artefacto y probar su estructura y reglas críticas.
- **Decisión del usuario:** Aprobó el contrato y el prompt v1 el 2026-12-04.
- **Resultado logrado:** Creado `src/main/resources/assistant/v1/contract.json` con las nueve herramientas, parámetros y esquemas estrictos; el prompt v1 fuerza confirmación explícita antes de `registrar_cita`, prohíbe diagnóstico y solo permite anunciar una cita confirmada tras resultado exitoso con estado `CONFIRMADA`. README actualizado. Pruebas del contrato en verde (2 tests, 0 fallos).

### Tarea 9: Integración frontend/backend — autenticación y doctores
- **Fecha y hora:** 2026-12-04 13:49 (America/Lima, UTC-05:00)
- **Detalle de la tarea:** Alinear el adaptador frontend de autenticación y doctores con los contratos REST y corregir el permiso por rol de la lista de doctores.
- **Instrucción o prompt del usuario:** «primero realicemos la integración de backend y frontend»; aprobó iniciar por autenticación y doctores.
- **Propuesta:** Normalizar respuestas snake_case para las vistas, enviar los cuerpos REST documentados y comprobar que `GET /api/v1/doctors` solo permita el rol PACIENTE.
- **Decisión del usuario:** Aprobó el primer paso (autenticación y doctores), con revisión antes de avanzar al siguiente.
- **Resultado logrado:** Adaptadores frontend para listar doctores y gestión administrativa, incluyendo paginación, horarios y creación con campos snake_case; prueba del contrato agregada. Corregida la autorización de `GET /api/v1/doctors` para exigir rol PACIENTE según `Contratos_Rest.md`. Frontend: 12 pruebas aprobadas. Backend `DoctorControllerTests`: 6 aprobadas. Las pruebas backend se ejecutaron con Maven desde la caché local porque `mvnw.cmd` falló al evaluar `Get-Item ... .Target[0]` en PowerShell.

### Tarea 10: Contrato e implementación inicial de conversación del asistente
- **Fecha y hora:** 2026-12-04 15:31 (America/Lima, UTC-05:00)
- **Detalle de la tarea:** Documentar e iniciar el endpoint autenticado de conversación, conservar el contexto reciente en el cliente y mantener la regla de no persistir conversaciones.
- **Instrucción o prompt del usuario:** «realicemos la implementación la tarea 10». La versión aprobada establece que el cliente conserva y envía los mensajes recientes; el endpoint requiere JWT; las herramientas derivan identidad del JWT; las citas se consultan mediante tools; y al cerrar o reiniciar la sesión el cliente descarta el contexto.
- **Propuesta:** Implementar primero la entrada REST autenticada, validación y delegación del contexto al servicio, con pruebas antes del código. Separar la integración de Function Calling como siguiente unidad revisable.
- **Decisión del usuario:** Aprobó esta versión del flujo y solicitó documentarla.
- **Resultado logrado:** README y `Contratos_Rest.md` documentan el contrato. Añadidos DTOs, controlador autenticado y servicio de conversación que envía los mensajes al deployment configurado sin persistirlos; el ID de usuario se deriva del `subject` JWT. `AssistantControllerTests`: 3 pruebas aprobadas. Añadido el ejecutor local de `listar_doctores`, que usa el servicio existente de doctores activos y rechaza argumentos extra; `AssistantToolExecutorTests`: 3 pruebas aprobadas. La herramienta aún no está conectada al ciclo de llamadas de Foundry. Las demás herramientas y consultas de citas siguen pendientes.

- **Actualizaci�n (2026-12-04 16:10, America/Lima):** Se verific� que Spring ya importa .env desde pplication.yaml y que las cuatro variables de Azure est�n configuradas, sin mostrar sus valores. Se limit� la prueba autom�tica de conectividad al inicio mediante AZURE_AI_SMOKE_TEST_ENABLED, desactivada por defecto; el llamado ordinario al modelo ocurre bajo demanda mediante el endpoint autenticado.

- **Actualizaci�n (2026-12-04 16:25, America/Lima):** Prueba temporal por consola ejecutada con el SDK OpenAI del proyecto, el deployment y la clave configurados en .env. Se envi� una �nica consulta general: ��Cu�l es la capital del Per�?�. El modelo respondi� �La capital del Per� es Lima�. La prueba temporal se elimin� despu�s de ejecutarla; no quedaron cambios de c�digo de esa comprobaci�n.

### Tarea 11: Registro de pacientes con datos de identidad y contacto
- **Fecha y hora:** 2026-12-05 (America/Lima, UTC-05:00)
- **Detalle de la tarea:** Ampliar el registro público para solicitar DNI, nombres, apellidos, celular, contraseña y confirmación, y crear en la misma operación el usuario y su perfil de paciente.
- **Instrucción o prompt del usuario:** «el registro de usuarios si debe pedir DNI, nombre, apellido, celular, contraseña y confirma contraseña»; aprobó la propuesta de implementación backend por etapas.
- **Propuesta:** Validar el contrato completo en backend, persistir el perfil asociado de forma transaccional, mantener el login sin cambios y revisar esta unidad antes de iniciar otra. Para Azure, el usuario aclaró que ACR almacenará las imágenes de contenedor.
- **Decisión del usuario:** Aprobó iniciar el registro backend; indicó que utilizará ACR para imágenes de contenedor.
- **Resultado logrado:** Actualizados `RegisterRequest`, `AuthController`, `AuthService`, manejo de duplicidad DNI y perfil JPA `Patient` con su repositorio. Actualizados README y `Contratos_Rest.md`. Pruebas enfocadas `AuthControllerTests` y `AuthServiceTests`: 21 aprobadas, 0 fallos.

### Tarea 12: Actualizar colección Postman y ejecutar suite completa
- **Fecha y hora:** 2026-12-05 (America/Lima, UTC-05:00)
- **Detalle de la tarea:** Alinear el request de registro de pacientes de la colección Postman con el contrato ampliado y verificar todos los tests del backend.
- **Instrucción o prompt del usuario:** «actualiza la coleccion de postman y verifica todos los test».
- **Propuesta:** Actualizar el request con los campos requeridos y valores únicos por ejecución; validar la colección y ejecutar la suite Maven completa.
- **Decisión del usuario:** Solicitó la actualización y verificación.
- **Resultado logrado:** `register-patient.request.yaml` ahora envía DNI, nombres, apellidos, celular, contraseña y confirmación; el script genera correo y DNI para cada ejecución. `postman collection lint postman/collections/auth-endpoints`: sin errores ni advertencias. Maven ejecutó 53 tests: 52 pasaron y `BackendApplicationTests.contextLoads` falló porque Spring no encuentra un bean `com.fasterxml.jackson.databind.ObjectMapper` requerido por `AssistantService`. El error ocurre al iniciar el contexto general y no en las pruebas del registro.

### Tarea 13: Alinear el módulo assistant con Jackson 3
- **Fecha y hora:** 2026-12-05 (America/Lima, UTC-05:00)
- **Detalle de la tarea:** Corregir el uso de Jackson 2 en el módulo del asistente para integrarse con el mapper Jackson 3 auto-configurado por Spring Boot 4.
- **Instrucción o prompt del usuario:** «alinear a jackson 3».
- **Propuesta:** Migrar el servicio, el ejecutor de herramientas y sus pruebas a `tools.jackson`; añadir cobertura para JSON inválido y verificar el inicio de la aplicación y la suite completa.
- **Decisión del usuario:** Solicitó alinear Jackson.
- **Resultado logrado:** `AssistantService` y `AssistantToolExecutor` usan Jackson 3; las pruebas del contrato y del ejecutor también. La carga de argumentos JSON inválidos sigue retornando `IllegalArgumentException`. `BackendApplicationTests.contextLoads` ya inicia correctamente. Suite completa: 54 tests, 0 fallos.

### Tarea 14: Unificar alta de cuenta y perfil de paciente
- **Fecha y hora:** 2026-12-06 (America/Lima, UTC-05:00)
- **Detalle de la tarea:** Eliminar el endpoint duplicado `POST /api/v1/patients`, mantener la creación del paciente dentro de `POST /api/v1/auth/register` y asignar la persistencia del perfil al módulo `paciente`.
- **Instrucción o prompt del usuario:** «apliquemos el plan de implementación»; referido al plan aprobado de eliminar el alta duplicada y alinear registro e identidad antes de abordar citas y Function Calling.
- **Propuesta:** Corregir primero pruebas, luego implementación; alinear contratos REST, contrato de herramientas y README; verificar pruebas y detenerse para revisión antes de la siguiente etapa.
- **Decisión del usuario:** Aprobó aplicar el plan de implementación.
- **Resultado logrado:** `AuthService` delega la creación del perfil a `PatientService`; el contrato REST y el README ya no definen `POST /api/v1/patients`; el contrato de Function Calling ya no incluye `registrar_paciente` y está versionado como 1.1.0. Pruebas enfocadas y suite completa pendientes al cierre de esta tarea.
- **Verificación final:** JSON del contrato válido; pruebas enfocadas: 26 aprobadas, 0 fallos; suite completa: 58 aprobadas, 0 fallos.
- **Nota de cierre:** La verificación final registrada arriba reemplaza el estado provisional de pruebas pendientes indicado en el resultado inicial.

### Tarea 15: Consultar disponibilidad para citas
- **Fecha y hora:** 2026-12-07 (America/Lima, UTC-05:00)
- **Detalle de la tarea:** Iniciar la implementación de citas con `GET /api/v1/appointments/availability`, usando el esquema Flyway existente y respetando horarios médicos, turnos ocupados y horas transcurridas.
- **Instrucción o prompt del usuario:** «aprobado», autorizando continuar con el plan de implementación de citas y Function Calling después de revisar la fase de registro e identidad.
- **Propuesta:** Empezar con una operación vertical; definir primero pruebas de servicio y endpoint, implementar el mapeo de la tabla `appointments`, validar acceso solo para pacientes y ejecutar la suite completa antes de continuar.
- **Decisión del usuario:** Aprobó continuar con el plan.
- **Resultado logrado:** Implementados mapeo JPA y repositorio de `appointments`, cálculo de disponibilidad con exclusión de reservas vigentes/citas confirmadas y horas pasadas, endpoint con `doctor_id` y `date`, y autorización de rol `PACIENTE`. Pruebas enfocadas: 7 aprobadas; suite del backend: 65 aprobadas, 0 fallos. Las demás operaciones de citas y tools quedan pendientes de revisión de esta unidad.

### Tarea 16: Habilitar Function Calling para consultar disponibilidad
- **Fecha y hora:** 2026-12-07 (America/Lima, UTC-05:00)
- **Detalle de la tarea:** Conectar la herramienta `consultar_disponibilidad` al modelo y ejecutor, reutilizando el servicio REST de disponibilidad.
- **Instrucción o prompt del usuario:** «APROBADO», aprobación de la primera unidad de citas y autorización para continuar con el plan.
- **Propuesta:** Añadir cobertura de contrato estricto, validación/despacho de argumentos y continuidad del ciclo de herramientas con identidad autenticada.
- **Decisión del usuario:** Aprobó continuar.
- **Resultado logrado:** El modelo declara la herramienta `consultar_disponibilidad`; el ejecutor valida `doctor_id` y fecha ISO, y delega en `AppointmentService`. Las pruebas enfocadas del contrato, ejecutor y servicio conversacional: 11 aprobadas. Suite completa pendiente de registrar en la revisión final de esta unidad.
- **Verificación final:** Pruebas enfocadas: 11 aprobadas; suite completa: 69 pruebas aprobadas, 0 fallos/errores. Esta verificación reemplaza el estado provisional pendiente.
