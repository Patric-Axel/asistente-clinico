# Registro de tareas asistidas por IA

## 2026-12-05 — Registro completo y chat con Function Calling

- **Detalle:** Completar los datos obligatorios de registro de paciente y conectar el chat autenticado al endpoint de mensajes, pasando el historial reciente solo en memoria. Habilitar en Azure OpenAI únicamente la función `listar_doctores`, que es la tool ya ejecutada por el backend.
- **Prompt del usuario:** «vamos con el paso 1 y luego con el paso 2 realizas las pruebas y nos detenemos a revisar el flujo».
- **Propuesta:** Paso 1: alinear formulario, adaptador y mock al contrato de registro. Paso 2: conectar el chat con `POST /api/v1/assistant/messages` y el ciclo de Function Calling existente; conservar en el cliente el historial reciente y reiniciarlo cuando se reinicie o cierre la pantalla.
- **Decisión del usuario:** Aprobó ejecutar ambos pasos y detenerse para revisar el flujo después de las pruebas.
- **Resultado logrado:** Formulario y mock incluyen correo, DNI, nombres, celular, contraseña y confirmación. El chat envía los mensajes recientes al backend y añade la respuesta; el historial no se persiste. El backend anuncia solo `listar_doctores` al modelo, ejecuta su resultado y solicita la respuesta final, con máximo de tres rondas de tools. Las operaciones sobre pacientes y citas siguen sin estar disponibles. Pruebas: frontend 22/22 con `VITE_USE_MOCKS=true`; build frontend exitoso; backend 55/55. El modo mock se habilitó solo para las pruebas porque `frontend/.env` selecciona backend real y la suite de navegación requiere el mock.

## 2026-12-04 — Documentación y guía del frontend

- **Detalle:** Alinear la documentación de frontend con las responsabilidades del backend y crear una guía propia para frontend.
- **Prompt del usuario:** «vamos a realizar la siguiente tarea Pantallas de login y registro, access token en memoria con renovación automática y layouts de paciente y recepción sobre mocks. ten en cuenta las especificaciones del backend\README.md, vamos a trabajar dentro de la carpeta frontend. la documentación necesaria esta dentro backend. respeta el backend\AGENTS.md. antes de empezar de realizar el cambio indicame el plan que vas a realizar.» Luego: «el plan es correcto actualiza el readme con de frontend para que mantenga la consitencia del readme del backend cada uno con su propia responsabilidad. y crea un propio agents para frontend con la base del agents de backend. luego de ello el plan está aprobado. pedir mi confirmación despues de cada paso.»
- **Propuesta:** Actualizar `frontend/README.md`, crear `frontend/AGENTS.md` basado en las pautas de backend y avanzar por pasos funcionales solicitando confirmación entre ellos.
- **Decisión del usuario:** Plan aprobado; pidió confirmación después de cada paso.
- **Resultado logrado:** Documentación actualizada conforme a los contratos actuales; guía propia del frontend creada. Paso 1 pendiente de revisión del usuario.

## 2026-12-04 — Pantallas de login y registro

- **Detalle:** Alinear el registro público con el contrato de `POST /auth/register` y mostrar errores y confirmación de registro en las pantallas.
- **Prompt del usuario:** «Pantallas de login y registro, access token en memoria con renovación automática y layouts de paciente y recepción sobre mocks», con instrucción posterior de confirmar cada paso. Paso 1 aprobado por el usuario.
- **Propuesta:** Completar las pantallas públicas y adaptar la respuesta/error del cliente real al formato documentado.
- **Decisión del usuario:** Aprobó el paso 1; se requiere confirmación al presentar este paso.
- **Resultado logrado:** El registro envía solo correo y contraseña según contrato; login y registro muestran los estados de éxito/error; el adaptador de login normaliza la respuesta snake_case y el cliente lee el envelope de error del backend. Paso 2 pendiente de revisión del usuario.

## 2026-12-04 — Access token en memoria y renovación

- **Detalle:** Implementar la renovación automática y el cierre de sesión según los cuerpos y encabezados definidos por el backend.
- **Prompt del usuario:** «Pantallas de login y registro, access token en memoria con renovación automática y layouts de paciente y recepción sobre mocks», con instrucción de solicitar confirmación después de cada paso. Paso 2 aprobado por el usuario.
- **Propuesta:** Mantener tokens reales en memoria, renovar 60 segundos antes de expirar, enviar el refresh token en el cuerpo de refresh/logout y conservar la restauración local solo para mocks.
- **Decisión del usuario:** Aprobó el paso 2; se requiere confirmación al presentar este paso.
- **Resultado logrado:** La sesión usa tokens en memoria para backend real, la renovación concurrente se comparte y sigue el contrato, logout envía Bearer más refresh token, y los mocks mantienen su propia restauración. Verificación solicitada por el usuario: `npm.cmd test`, 1 archivo y 6 pruebas aprobados. Paso 3 pendiente de revisión del usuario.

## 2026-12-04 — Diseño responsive de las áreas por rol

- **Detalle:** Actualizar los layouts de paciente y recepción y presentar los mocks con una interfaz cálida y adaptable a móvil.
- **Prompt del usuario:** «aprobado, crea un diseño UI/UX responsiva y calida.»
- **Propuesta:** Unificar el shell de navegación, mejorar las vistas de paciente y recepción y aplicar estilos responsivos con estados vacíos y tablas adaptables.
- **Decisión del usuario:** Aprobó el paso 3 y pidió el diseño UI/UX responsive y cálido.
- **Resultado logrado:** Layout y páginas actualizados. `npm.cmd test`: 1 archivo y 6 pruebas aprobados. `npm.cmd run build`: build de producción completado. Paso 4 pendiente de revisión del usuario.

## 2026-12-04 — Integración con backend: autenticación y doctores

- **Detalle:** Conectar y validar el adaptador frontend de autenticación y doctores con los contratos REST existentes, y alinear el acceso por rol del listado de doctores.
- **Prompt del usuario:** «primero realicemos la integración de backend y frontend»; aprobó iniciar por autenticación y doctores y pidió confirmación después de cada paso.
- **Propuesta:** Normalizar campos snake_case en el adaptador real, enviar requests en el formato documentado y verificar los permisos definidos por el backend.
- **Decisión del usuario:** Aprobó el primer paso de integración; el siguiente paso queda sujeto a revisión.
- **Resultado logrado:** Las funciones de auth ya enviaban refresh/logout conforme al contrato y se añadieron pruebas del adaptador de doctores, paginación y alta. Corregido el comentario obsoleto del proxy de Vite sobre cookies. `npm.cmd test`: 2 archivos y 12 pruebas aprobados. Backend `DoctorControllerTests`: 6 pruebas aprobadas; `GET /api/v1/doctors` ahora exige `PACIENTE`, conforme al contrato. Pendiente la revisión del usuario antes del siguiente paso.

## 2026-12-04 — Integración frontend/backend: perfil y listados administrativos

- **Detalle:** Alinear en el adaptador real las respuestas y parámetros de perfil, pacientes y citas administrativas con `backend/Contratos_Rest.md`.
- **Prompt del usuario:** «aprobar la siguiente integración».
- **Propuesta:** Añadir normalización de respuestas `snake_case` y conversión de filtros a los nombres del contrato, validando el formato mediante pruebas del adaptador.
- **Decisión del usuario:** Aprobó continuar con la integración después del paso de autenticación y doctores.
- **Resultado logrado:** `patients.me` y `patients.byDni` normalizan los datos personales; los listados administrativos normalizan paginación y nombres de pacientes/doctores; filtros de citas se envían como `doctor_id`, `patient_id` y `date_from`. Solicitudes de disponibilidad/reserva y cancelación usan los campos definidos por el contrato. `npm.cmd test`: 2 archivos, 15 pruebas aprobadas. `npm.cmd run build`: exitoso. Los controladores backend de pacientes y citas aún no existen; estos adaptadores no pueden validar llamadas reales hasta que se implementen esas rutas.

## 2026-12-04 — Alcance de integración por endpoints disponibles

- **Detalle:** Limitar el modo backend a rutas que ya están implementadas y mantener los adaptadores de contratos pendientes preparados para una etapa posterior.
- **Prompt del usuario:** «los contratos que faltan implementar dejalos listos para su posterior integración. solo integra lo que hay por el momento. Aprobado».
- **Propuesta:** Mantener los adaptadores contractuales pendientes en `realApi`, pero hacer que el selector del modo backend solo active autenticación y doctores; mostrar un error claro para módulos sin endpoint en lugar de enviar solicitudes a rutas inexistentes.
- **Decisión del usuario:** Aprobó el alcance limitado a endpoints existentes.
- **Resultado logrado:** `createApi(false)` activa autenticación y doctores reales; llamadas a perfil, pacientes y citas quedan deshabilitadas con error `FEATURE_NOT_IMPLEMENTED`. En modo mocks continúa disponible `mockApi`. README actualizado para explicar el alcance. `npm.cmd test`: 3 archivos y 17 pruebas aprobados. `npm.cmd run build`: exitoso.
