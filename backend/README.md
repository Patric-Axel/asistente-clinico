# Asistente Clínico-Administrativo

Sistema web de gestión clínico-administrativa que permite administrar
pacientes, doctores y citas médicas, incorporando un asistente
conversacional de inteligencia artificial para atender solicitudes de
los pacientes mediante lenguaje natural.

El asistente utiliza **Azure AI Foundry con Function Calling** para
interpretar las solicitudes y solicitar operaciones al backend. La IA no
accede directamente a la base de datos: todas las operaciones pasan por
herramientas controladas y por las validaciones de negocio del servidor.

> **Estado:** MVP en desarrollo\
> **Versión de especificación:** ERS 1.0 (aprobada)\
> **Tipo de solución:** Aplicación web con asistente conversacional\
> **Arquitectura:** Monolito modular

------------------------------------------------------------------------

## Tabla de contenido

-   [1. Descripción del proyecto](#1-descripción-del-proyecto)
-   [2. Objetivos](#2-objetivos)
-   [3. Alcance funcional del MVP](#3-alcance-funcional-del-mvp)
-   [4. Actores y permisos](#4-actores-y-permisos)
-   [5. Arquitectura y tecnologías](#5-arquitectura-y-tecnologías)
-   [6. Reglas de negocio](#6-reglas-de-negocio)
-   [7. Agenda, disponibilidad y
    reservas](#7-agenda-disponibilidad-y-reservas)
-   [8. Estados y transiciones de
    citas](#8-estados-y-transiciones-de-citas)
-   [9. Seguridad y restricciones de
    IA](#9-seguridad-y-restricciones-de-ia)
-   [10. Contratos de integración](#10-contratos-de-integración)
-   [11. Contratos REST](#11-contratos-rest)
-   [12. Contratos de Function
    Calling](#12-contratos-de-function-calling)
-   [13. Convenciones y formatos](#13-convenciones-y-formatos)
-   [14. Catálogo de errores](#14-catálogo-de-errores)
-   [15. Modelo de datos](#15-modelo-de-datos)
-   [16. Integridad y concurrencia](#16-integridad-y-concurrencia)
-   [17. Funcionalidades fuera del
    MVP](#17-funcionalidades-fuera-del-mvp)
-   [18. Criterios de aceptación](#18-criterios-de-aceptación)
-   [19. Próximos pasos](#19-próximos-pasos)

------------------------------------------------------------------------

## 1. Descripción del proyecto

El **Asistente Clínico-Administrativo** es una aplicación web orientada
a simplificar la atención administrativa de una clínica o consultorio.
Su propósito es centralizar la gestión de pacientes, doctores y citas, y
permitir que los pacientes realicen consultas y operaciones mediante una
conversación en lenguaje natural.

El paciente podrá interactuar con el asistente para registrarse,
consultar doctores, revisar horarios disponibles, reservar un horario,
confirmar una cita y cancelar sus propias citas cuando cumpla las
condiciones establecidas.

Por otro lado, la recepcionista contará con un panel administrativo para
registrar doctores con su especialidad y horario de atención, así como
consultar los registros de pacientes, doctores y citas.

La inteligencia artificial cumple el papel de **interfaz conversacional
y orquestador de herramientas**. No es responsable de autorizar
operaciones ni de garantizar la integridad de los datos. El backend es
la autoridad que autentica al usuario, comprueba permisos, valida las
reglas de negocio y persiste los cambios.

### Principio fundamental

**La IA propone y solicita; el backend valida y decide.**

La aplicación tiene un propósito administrativo. No reemplaza la
evaluación de profesionales de salud ni ofrece diagnósticos o
tratamientos médicos.

## 2. Objetivos

-   Implementar autenticación y autorización mediante Spring Security y
    JWT.
-   Separar los permisos de pacientes y recepcionistas.
-   Permitir que los pacientes interactúen con el sistema mediante
    lenguaje natural.
-   Consultar doctores y disponibilidad de horarios.
-   Registrar, reservar, confirmar y cancelar citas.
-   Retener temporalmente un horario durante cinco minutos mientras el
    paciente confirma.
-   Proporcionar una interfaz administrativa para recepción.
-   Integrar Azure AI Foundry mediante Function Calling.
-   Mantener una arquitectura modular que permita ampliar el sistema sin
    acoplar innecesariamente sus componentes.

## 3. Alcance funcional del MVP

### Módulo de autenticación

-   Registro público de cuentas de pacientes.
-   Inicio y cierre de sesión.
-   Emisión de access token y refresh token.
-   Renovación automática del access token.
-   Autorización basada en roles.

### Módulo de pacientes

-   Registrar los datos personales del paciente.
-   Consultar si un DNI está registrado, respetando los permisos.
-   Listar doctores activos.
-   Consultar disponibilidad.
-   Reservar un horario.
-   Confirmar una reserva vigente.
-   Liberar una reserva antes de confirmarla.
-   Consultar una cita propia.
-   Cancelar una cita propia con la anticipación requerida.

Estas operaciones se ofrecen al paciente principalmente a través del
asistente conversacional.

### Módulo administrativo de recepción

-   Registrar doctores con especialidad y horario de atención.
-   Listar doctores.
-   Listar pacientes.
-   Listar citas.

La gestión de doctores está reservada al rol `RECEPCIONISTA`.

## 4. Actores y permisos

  -----------------------------------------------------------------------
  Actor / rol                         Responsabilidades
  ----------------------------------- -----------------------------------
  `PACIENTE`                          Gestionar su perfil, consultar
                                      doctores y disponibilidad,
                                      reservar, confirmar, consultar y
                                      cancelar sus propias citas.

  `RECEPCIONISTA`                     Registrar doctores y consultar los
                                      listados administrativos de
                                      doctores, pacientes y citas.

  `SISTEMA`                           Renovar tokens según el flujo
                                      establecido y liberar reservas
                                      vencidas mediante tareas
                                      programadas.

  Asistente IA                        Interpretar solicitudes y solicitar
                                      la ejecución de herramientas
                                      autorizadas. No posee autoridad
                                      propia sobre los datos.
  -----------------------------------------------------------------------

### Reglas de acceso

-   El registro público siempre crea usuarios con rol `PACIENTE`.
-   Las cuentas `RECEPCIONISTA` se crean previamente; no existe
    autoasignación pública de ese rol.
-   Un paciente no puede acceder a operaciones administrativas.
-   Un paciente solo puede consultar o cancelar sus propias citas.
-   Un paciente solo puede consultar su propio DNI.
-   Las operaciones protegidas requieren autenticación.
-   El backend obtiene la identidad del usuario desde el contexto
    autenticado, no desde datos enviados por el cliente o por el modelo.

## 5. Arquitectura y tecnologías

### Estilo arquitectónico

**Monolito modular.** Los módulos pertenecen a una misma aplicación
backend, pero mantienen responsabilidades separadas. La integración de
IA se realiza a través de herramientas expuestas de forma controlada por
el backend.

### Stack definido en la ERS

  Componente               Tecnología
  ------------------------ -----------------------
  Lenguaje backend         Java
  Framework backend        Spring Boot
  Persistencia             MySQL
  Seguridad                Spring Security + JWT
  IA                       Azure AI Foundry
  Integración IA-backend   Function Calling
  API                      REST / JSON

La ERS no fija un framework de frontend ni una herramienta concreta de
migraciones de base de datos.

### Responsabilidades por capa

-   **Frontend:** presenta el panel administrativo y la experiencia
    conversacional; gestiona la interacción con la API y el flujo de
    renovación de tokens.
-   **Backend:** autentica, autoriza, valida entradas, aplica reglas de
    negocio, controla reservas y transiciones de estado, y persiste los
    datos.
-   **MySQL:** mantiene los registros y aplica restricciones de
    integridad y unicidad.
-   **Azure AI Foundry:** interpreta el lenguaje natural y solicita
    herramientas disponibles.
-   **Herramientas (tools):** adaptan las solicitudes del modelo a
    operaciones de negocio controladas por el backend.

## 6. Reglas de negocio

  -----------------------------------------------------------------------
  Código                  Regla                   Descripción
  ----------------------- ----------------------- -----------------------
  RN-01                   Autenticación           Todo usuario debe
                                                  autenticarse para
                                                  acceder a
                                                  funcionalidades
                                                  protegidas.

  RN-02                   Autorización            Cada operación valida
                                                  los permisos del
                                                  usuario. Un paciente no
                                                  accede a recepción ni a
                                                  información privada de
                                                  otros pacientes.

  RN-03                   DNI único               No se permiten
                                                  pacientes duplicados
                                                  con el mismo DNI. El
                                                  DNI tiene exactamente
                                                  ocho dígitos numéricos.

  RN-04                   Disponibilidad          Se consulta la
                                                  disponibilidad antes de
                                                  reservar, pero la
                                                  validación definitiva
                                                  siempre la ejecuta el
                                                  backend.

  RN-05                   Reserva temporal        Al seleccionar un
                                                  horario disponible se
                                                  crea una reserva
                                                  temporal de cinco
                                                  minutos. No pueden
                                                  coexistir dos reservas
                                                  válidas para el mismo
                                                  doctor y horario.

  RN-06                   Confirmación persistida Una cita solo está
                                                  confirmada cuando el
                                                  backend valida la
                                                  reserva y persiste el
                                                  cambio. La respuesta de
                                                  la IA no constituye
                                                  confirmación.

  RN-07                   Cancelación             El paciente solo
                                                  cancela sus propias
                                                  citas confirmadas y con
                                                  al menos 24 horas de
                                                  anticipación. La
                                                  cancelación libera el
                                                  horario.

  RN-08                   Integridad              Las operaciones de
                                                  reserva, confirmación y
                                                  cancelación deben
                                                  mantener la
                                                  consistencia de la base
                                                  de datos.

  RN-09                   Confirmación explícita  El asistente solo
                                                  solicita
                                                  `registrar_cita`
                                                  después de que el
                                                  paciente confirme
                                                  explícitamente la
                                                  propuesta.

  RN-10                   Un horario por paciente Un paciente no puede
                                                  tener dos citas o
                                                  reservas válidas en el
                                                  mismo horario, incluso
                                                  si corresponden a
                                                  doctores distintos.
  -----------------------------------------------------------------------

### Consideraciones de aplicación

-   La disponibilidad mostrada es informativa; el backend vuelve a
    validar al crear la reserva.
-   El paciente no puede confirmar una reserva vencida.
-   Una reserva temporal puede liberarse en cualquier momento antes de
    confirmarse.
-   La regla de 24 horas aplica a citas en estado `CONFIRMADA`, no a
    reservas pendientes.
-   La identidad del paciente siempre procede del JWT/contexto
    autenticado.

## 7. Agenda, disponibilidad y reservas

### Horario general

-   Horario del consultorio: **08:00 a 18:00**.
-   Cada doctor tiene su propio rango de atención, dentro del horario
    general.
-   Duración de cada consulta: **45 minutos**.
-   Los inicios se generan en horas exactas, cada **60 minutos**.
-   No se permiten inicios como 08:45 o 09:45.
-   El intervalo de 15 minutos entre consultas no se ofrece como horario
    reservable.
-   Solo se ofrecen horarios cuya consulta completa de 45 minutos cabe
    en el rango del doctor.

Ejemplo: si un doctor atiende de 08:00 a 13:00, los inicios posibles son
08:00, 09:00, 10:00, 11:00 y 12:00, siempre sujetos a disponibilidad.

### Reserva de cinco minutos

1.  El paciente selecciona un doctor, una fecha y un horario disponible.
2.  El backend vuelve a validar el horario y los conflictos del
    paciente.
3.  El backend crea un registro en `appointments` con estado
    `RESERVADA`.
4.  El backend calcula `expires_at = hora_de_creacion + 5 minutos`.
5.  El horario queda retenido durante esos cinco minutos.
6.  El asistente informa al paciente del horario retenido y solicita
    confirmación explícita.
7.  Si confirma dentro del plazo, el backend cambia el estado a
    `CONFIRMADA`.
8.  Si no confirma, la reserva pasa a `EXPIRADA` y el horario se libera.
9.  Si el paciente abandona el proceso antes de confirmar, se puede
    liberar la reserva.

El plazo se cuenta desde la creación efectiva de la reserva en el
backend, no desde el mensaje del usuario ni desde la respuesta del
modelo.

### Expiración

La expiración se controla de dos maneras:

-   Una tarea programada marca como `EXPIRADA` las reservas `RESERVADA`
    cuyo `expires_at` ya venció.
-   El backend también comprueba el vencimiento al consultar
    disponibilidad y al intentar confirmar. Al reservar, puede marcar
    como expiradas, dentro de la misma transacción, las reservas
    vencidas del horario afectado.

## 8. Estados y transiciones de citas

La reserva y la cita son la misma entidad y comparten el mismo
identificador en la tabla `appointments`.

  Estado         Significado
  -------------- -------------------------------------------------------
  `RESERVADA`    Horario retenido temporalmente durante cinco minutos.
  `CONFIRMADA`   Cita registrada correctamente por el backend.
  `CANCELADA`    Reserva o cita cancelada por un actor autorizado.
  `EXPIRADA`     Reserva temporal vencida sin confirmación.

### Transiciones permitidas

``` text
RESERVADA ──confirmación válida──> CONFIRMADA
RESERVADA ──vencimiento──────────> EXPIRADA
RESERVADA ──liberación───────────> CANCELADA
CONFIRMADA ──cancelación válida──> CANCELADA
```

No se permiten transiciones distintas de las definidas. Una cita
confirmada solo puede cancelarse si faltan al menos 24 horas para
`start_at`.

## 9. Seguridad y restricciones de IA

El backend es la autoridad de seguridad y de negocio.

### Responsabilidades

  Responsabilidad                         Componente responsable
  --------------------------------------- ------------------------
  Verificar JWT                           Backend
  Verificar roles                         Backend
  Obtener identidad del paciente          Backend
  Validar disponibilidad                  Backend
  Crear y expirar reservas                Backend
  Confirmar y cancelar citas              Backend
  Interpretar lenguaje natural            Modelo IA
  Seleccionar qué herramienta solicitar   Modelo IA
  Responder conversacionalmente           Modelo IA

### Restricciones obligatorias

-   El modelo no tiene credenciales de MySQL.
-   El modelo no se conecta directamente a la base de datos.
-   El modelo no puede ejecutar código arbitrario.
-   El modelo solo puede solicitar herramientas expresamente definidas.
-   El backend valida todos los argumentos recibidos desde el modelo.
-   Las herramientas tienen permisos y operaciones limitados.
-   Las herramientas no reciben `user_id`, `patient_id` ni tokens
    enviados por el modelo.
-   La identidad se obtiene del contexto autenticado de la solicitud.
-   Los datos personales no se exponen innecesariamente en
    conversaciones ni registros.
-   Las operaciones críticas registran quién las ejecutó y cuándo.
-   La IA no puede confirmar una cita por su cuenta: debe existir una
    reserva vigente del paciente autenticado y una confirmación
    explícita del paciente.

## 10. Contratos de integración

El sistema define dos contratos principales:

1.  **Contrato REST:** comunicación entre frontend y backend.
2.  **Contrato de herramientas:** comunicación entre Azure AI Foundry y
    las operaciones controladas del backend.

Cada herramienta debe reutilizar la misma lógica de negocio que su
endpoint REST equivalente. No se deben implementar reglas distintas para
las llamadas de IA.

## 11. Contratos REST

Base común: `/api/v1`

### 11.1 Autenticación

  -------------------------------------------------------------------------------
  Método            Endpoint                  Función           Acceso
  ----------------- ------------------------- ----------------- -----------------
  POST              `/api/v1/auth/register`   Registrar cuenta  Público
                                              de paciente       

  POST              `/api/v1/auth/login`      Iniciar sesión    Público

  POST              `/api/v1/auth/refresh`    Renovar access    Público con
                                              token             refresh token

  POST              `/api/v1/auth/logout`     Cerrar sesión y   Autenticado
                                              revocar refresh   
                                              token             
  -------------------------------------------------------------------------------

**Registro --- `POST /api/v1/auth/register`**

Entrada:

  Campo        Tipo       Obligatorio Regla
  ------------ -------- ------------- --------------------------------------
  `email`      string              Sí Correo válido, máximo 120 caracteres
  `password`   string              Sí Entre 8 y 72 caracteres

Respuesta `201 Created`: `user_id`, `email`, `role`. El rol creado es
siempre `PACIENTE`.

Errores: `400 VALIDATION_ERROR`, `409 EMAIL_ALREADY_EXISTS`.

**Inicio de sesión --- `POST /api/v1/auth/login`**

Entrada: `email`, `password`.

Respuesta `200 OK`:

-   `access_token`: JWT con vigencia de 15 minutos.
-   `refresh_token`: credencial de renovación; en la base de datos se
    guarda únicamente su huella.
-   `token_type`: `Bearer`.
-   `expires_in`: `900`.
-   `user`: objeto con `id`, `email` y `role`.

Errores: `400 VALIDATION_ERROR`, `401 INVALID_CREDENTIALS`.

**Renovación --- `POST /api/v1/auth/refresh`**

Entrada: `refresh_token`.

Respuesta `200 OK`: nuevo `access_token`, `token_type` y `expires_in`.
El frontend invoca el endpoint automáticamente según el ciclo de 15
minutos. La ERS establece que el refresh token no cambia durante la
renovación y tiene un vencimiento máximo configurable.

La vigencia inicial es de 30 días y se configura mediante
`REFRESH_TOKEN_LIFETIME` (por ejemplo, `30d`).

Errores: `400 VALIDATION_ERROR`, `401 REFRESH_TOKEN_INVALID`.

**Cierre --- `POST /api/v1/auth/logout`**

Requiere `Authorization: Bearer <access_token>` y recibe `refresh_token`
en el cuerpo. El refresh token debe pertenecer al usuario autenticado.

Respuesta: `204 No Content`. El refresh token queda revocado. El access
token conserva su vigencia máxima de 15 minutos.

### 11.2 Pacientes y doctores

  ------------------------------------------------------------------------------------
  Método            Endpoint                       Función           Acceso
  ----------------- ------------------------------ ----------------- -----------------
  POST              `/api/v1/patients`             Registrar perfil  `PACIENTE`
                                                   del paciente      

  GET               `/api/v1/patients/dni/{dni}`   Consultar         `PACIENTE`,
                                                   registro por DNI  `RECEPCIONISTA`
                                                                     con restricciones

  GET               `/api/v1/patients/me`          Consultar perfil  `PACIENTE`
                                                   propio (apoyo de  
                                                   validación)       

  GET               `/api/v1/doctors`              Listar doctores   `PACIENTE`
                                                   activos           
  ------------------------------------------------------------------------------------

**Registro de paciente --- `POST /api/v1/patients`**

Entrada:

  Campo          Tipo       Obligatorio Regla
  -------------- -------- ------------- --------------------------------------------
  `dni`          string              Sí Exactamente 8 dígitos; único
  `first_name`   string              Sí 1 a 80 caracteres
  `last_name`    string              Sí 1 a 80 caracteres
  `phone`        string              No 7 a 20 caracteres; dígitos, espacios y `+`

El `user_id` se obtiene del JWT, nunca del cuerpo de la solicitud.

Respuesta `201 Created`: `id`, `dni`, `first_name`, `last_name`,
`phone`, `created_at`.

Errores: `400 VALIDATION_ERROR`, `403 ACCESS_DENIED`,
`409 DNI_ALREADY_EXISTS`, `409 PATIENT_PROFILE_EXISTS`.

**Consulta por DNI --- `GET /api/v1/patients/dni/{dni}`**

El DNI debe contener exactamente ocho dígitos. Un paciente solo puede
consultar su propio DNI; la recepcionista puede consultar cualquiera.

Respuesta `200 OK`: `registered` y, cuando corresponda, `patient`.

Errores: `400 VALIDATION_ERROR`, `403 ACCESS_DENIED`.

**Doctores --- `GET /api/v1/doctors`**

Devuelve doctores activos con `id`, `first_name`, `last_name`,
`specialty` y `schedules` (`day_of_week`, `start_time`, `end_time`).

### 11.3 Citas

  --------------------------------------------------------------------------------------------------------
  Método            Endpoint                                           Función           Acceso
  ----------------- -------------------------------------------------- ----------------- -----------------
  GET               `/api/v1/appointments/availability`                Consultar         `PACIENTE`
                                                                       horarios libres   

  POST              `/api/v1/appointments/reservations`                Crear reserva     `PACIENTE`
                                                                       temporal          

  POST              `/api/v1/appointments/reservations/{id}/confirm`   Confirmar reserva Dueño de la
                                                                                         reserva

  DELETE            `/api/v1/appointments/reservations/{id}`           Liberar reserva   Dueño de la
                                                                       no confirmada     reserva

  GET               `/api/v1/appointments/{id}`                        Consultar cita    Dueño de la cita

  PATCH             `/api/v1/appointments/{id}/cancel`                 Cancelar cita     Dueño de la cita
                                                                       confirmada        
  --------------------------------------------------------------------------------------------------------

**Consultar disponibilidad --- `GET /api/v1/appointments/availability`**

Parámetros query obligatorios:

-   `doctor_id`: identificador del doctor.
-   `date`: fecha actual o futura, formato `YYYY-MM-DD`.

Respuesta `200 OK`: `doctor_id`, `date`, `available_slots` (horas de
inicio ordenadas). No incluye citas confirmadas, reservas vigentes ni
horarios pasados.

Errores: `400 VALIDATION_ERROR`, `403 ACCESS_DENIED`,
`404 DOCTOR_NOT_FOUND`, `409 DOCTOR_INACTIVE`.

**Reservar horario --- `POST /api/v1/appointments/reservations`**

Entrada:

  ------------------------------------------------------------------------
  Campo            Tipo                       Obligatorio Regla
  ---------------- ---------------- --------------------- ----------------
  `doctor_id`      long                                Sí Doctor existente
                                                          y activo

  `date`           date                                Sí Hoy o fecha
                                                          posterior

  `time`           time                                Sí Hora exacta
                                                          `HH:00`, dentro
                                                          del horario del
                                                          doctor, no
                                                          pasada y con 45
                                                          minutos
                                                          completos
                                                          disponibles
  ------------------------------------------------------------------------

Respuesta `201 Created`:

-   `appointment_id`
-   `doctor_id`
-   `status`: `RESERVADA`
-   `start_at`
-   `end_at`
-   `expires_at`

Errores: `400 VALIDATION_ERROR`, `403 ACCESS_DENIED`,
`404 DOCTOR_NOT_FOUND`, `409 DOCTOR_INACTIVE`,
`409 PATIENT_PROFILE_REQUIRED`, `409 SLOT_UNAVAILABLE`,
`409 PATIENT_SLOT_CONFLICT`, `422 INVALID_SLOT`.

**Confirmar reserva ---
`POST /api/v1/appointments/reservations/{id}/confirm`**

Solo el paciente dueño de la reserva puede ejecutarlo. Cambia
`RESERVADA` a `CONFIRMADA`.

Respuesta `200 OK`: `appointment_id`, `status`, `doctor_id`, `start_at`,
`end_at`, `confirmed_at`.

Errores: `403 ACCESS_DENIED`, `404 APPOINTMENT_NOT_FOUND`,
`409 RESERVATION_EXPIRED`, `409 INVALID_STATE_TRANSITION`.

**Liberar reserva --- `DELETE /api/v1/appointments/reservations/{id}`**

Libera una reserva que todavía está en estado `RESERVADA`, cambiándola a
`CANCELADA`.

Respuesta `200 OK`: `appointment_id`, `status`, `cancelled_at`.

Errores: `403 ACCESS_DENIED`, `404 APPOINTMENT_NOT_FOUND`,
`409 INVALID_STATE_TRANSITION`.

**Consultar cita --- `GET /api/v1/appointments/{id}`**

Solo el dueño puede consultarla.

Respuesta `200 OK`: `appointment_id`, `status`, `doctor`, `start_at`,
`end_at`, `expires_at`, `created_at`, `confirmed_at`, `cancelled_at`.

Errores: `403 ACCESS_DENIED`, `404 APPOINTMENT_NOT_FOUND`.

**Cancelar cita --- `PATCH /api/v1/appointments/{id}/cancel`**

Solo permite cancelar una cita `CONFIRMADA` con al menos 24 horas de
anticipación respecto a `start_at`.

Respuesta `200 OK`: `appointment_id`, `status` (`CANCELADA`) y
`cancelled_at`.

Errores: `403 ACCESS_DENIED`, `404 APPOINTMENT_NOT_FOUND`,
`409 INVALID_STATE_TRANSITION`, `409 CANCELLATION_TOO_LATE`.

### 11.4 Administración

Todos estos endpoints requieren rol `RECEPCIONISTA`.

  ------------------------------------------------------------------------------
  Método                  Endpoint                       Función
  ----------------------- ------------------------------ -----------------------
  GET                     `/api/v1/admin/patients`       Listar pacientes

  GET                     `/api/v1/admin/appointments`   Listar citas

  GET                     `/api/v1/admin/doctors`        Listar doctores

  POST                    `/api/v1/admin/doctors`        Registrar doctor con
                                                         horario y especialidad
  ------------------------------------------------------------------------------

**Paginación:** `page` inicia en 0 y por defecto vale 0. `size` por
defecto vale 20 y tiene máximo 100. Las respuestas incluyen `content`,
`page`, `size`, `total_elements` y `total_pages`.

**Listado de pacientes:** admite filtro exacto opcional `dni`.

**Listado de citas:** admite `doctor_id`, `patient_id`, `status`,
`date_from` y `date_to`. `date_from` no puede ser posterior a `date_to`.

**Listado de doctores:** admite `active`; por defecto `true`.

**Registrar doctor --- `POST /api/v1/admin/doctors`**

Entrada:

  -----------------------------------------------------------------------------------
  Campo                       Tipo                       Obligatorio Regla
  --------------------------- ---------------- --------------------- ----------------
  `first_name`                string                              Sí 1 a 80
                                                                     caracteres

  `last_name`                 string                              Sí 1 a 80
                                                                     caracteres

  `specialty`                 string                              Sí 1 a 80
                                                                     caracteres

  `schedules`                 array                               Sí Al menos un
                                                                     elemento; sin
                                                                     días repetidos

  `schedules[].day_of_week`   string                              Sí `MONDAY` a
                                                                     `SUNDAY`

  `schedules[].start_time`    time                                Sí No antes de
                                                                     08:00

  `schedules[].end_time`      time                                Sí No después de
                                                                     18:00; posterior
                                                                     al inicio y con
                                                                     espacio para una
                                                                     consulta de 45
                                                                     minutos
  -----------------------------------------------------------------------------------

`consultation_duration` (45) y `slot_interval` (60) los establece el
backend.

Respuesta `201 Created`: datos del doctor, `active`, `schedules` y
`created_at`.

Errores: `400 VALIDATION_ERROR`, `403 ACCESS_DENIED`.

### 11.8 Asistente IA

`POST /api/v1/assistant/messages` envía al modelo en Azure AI Foundry los
mensajes recientes que el cliente conserva para la sesión. Requiere
autenticación mediante JWT. El cliente envía el contexto en orden cronológico,
incluyendo el mensaje actual; el backend no persiste la conversación ni el
proveedor guarda el historial. Al cerrar o reiniciar la sesión, el cliente
descarta el contexto.

Las herramientas obtienen la identidad del usuario desde el JWT autenticado;
nunca aceptan identificadores de usuario o paciente proporcionados en los
mensajes o argumentos del modelo. Para preguntas sobre citas y otros datos
vigentes, el asistente consulta las fuentes de datos mediante herramientas
autorizadas. El historial conversacional no otorga permisos ni es fuente de
verdad para esos datos.

Entrada:

```json
{
  "messages": [
    {"role": "user", "content": "¿Cuál es mi última cita?"},
    {"role": "assistant", "content": "Voy a consultar tus citas."},
    {"role": "user", "content": "¿Y cuándo es?"}
  ]
}
```

Respuesta `200 OK`: `{"response":"Tu última cita es el 7 de diciembre a las 09:00."}`

## 12. Contratos de Function Calling

Las nueve definiciones estrictas y el prompt de sistema v1 están
versionados en `src/main/resources/assistant/v1/contract.json`; ese
archivo es la fuente para integrar Function Calling.

Cada herramienta invoca la misma lógica de negocio que su endpoint REST
equivalente. Se ejecuta con la identidad del paciente autenticado.

  ----------------------------------------------------------------------------
  Herramienta                  Parámetros              Resultado principal
  ---------------------------- ----------------------- -----------------------
  `registrar_paciente`         `dni`, `first_name`,    Datos del paciente
                               `last_name`, `phone`    creado

  `buscar_paciente_por_dni`    `dni`                   `registered`, `patient`

  `listar_doctores`            Ninguno                 `doctors`

  `consultar_disponibilidad`   `doctor_id`, `date`     `doctor_id`, `date`,
                                                       `available_slots`

  `reservar_horario`           `doctor_id`, `date`,    `appointment_id`,
                               `time`                  `status`, `start_at`,
                                                       `end_at`, `expires_at`

  `registrar_cita`             `appointment_id`        `appointment_id`,
                                                       `status`,
                                                       `confirmed_at` y datos
                                                       de la cita

  `cancelar_reserva`           `appointment_id`        `appointment_id`,
                                                       `status`,
                                                       `cancelled_at`

  `cancelar_cita`              `appointment_id`        `appointment_id`,
                                                       `status`,
                                                       `cancelled_at`

  `consultar_cita_por_id`      `appointment_id`        Datos de la cita
  ----------------------------------------------------------------------------

### Restricciones del contrato de herramientas

-   Los campos marcados como obligatorios en el contrato deben enviarse.
-   Los tipos y validaciones son los mismos que los del endpoint REST
    equivalente.
-   Se rechazan parámetros desconocidos con `VALIDATION_ERROR`.
-   El modelo nunca envía `user_id`, `patient_id` ni tokens.
-   `registrar_cita` solo puede solicitarse después de la confirmación
    explícita del paciente.
-   El backend verifica que la reserva exista, pertenezca al paciente
    autenticado y siga vigente.
-   Los errores de herramienta utilizan el catálogo de errores del
    sistema, sin código HTTP.

### Formato de resultado de herramienta

Éxito:

``` json
{
  "success": true,
  "appointment_id": 1024,
  "status": "RESERVADA"
}
```

Error:

``` json
{
  "success": false,
  "error": {
    "code": "PATIENT_SLOT_CONFLICT",
    "message": "Ya tienes una cita o reserva en ese horario."
  }
}
```

Los campos concretos de éxito dependen de la herramienta invocada.

## 13. Convenciones y formatos

  Elemento                       Convención
  ------------------------------ ---------------------------------------------------
  Base de API                    `/api/v1`
  Formato de intercambio         JSON UTF-8
  Nombres de campos              `snake_case`
  Fecha                          `YYYY-MM-DD`
  Hora                           `HH:mm`
  Fecha y hora                   ISO-8601 con desplazamiento
  Zona horaria de persistencia   `America/Lima`
  Desplazamiento de ejemplo      `-05:00`
  Autenticación                  `Authorization: Bearer <access_token>`
  Access token                   15 minutos (900 segundos)
  Paginación                     `page` desde 0; `size` por defecto 20, máximo 100

Todos los endpoints protegidos requieren
`Authorization: Bearer <access_token>`, excepto registro, login y
refresh.

### Códigos de éxito

-   `200 OK`: consulta o actualización.
-   `201 Created`: creación de un recurso.
-   `204 No Content`: operación exitosa sin cuerpo de respuesta.

### Formato general de error

``` json
{
  "success": false,
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Los datos enviados no son válidos.",
    "details": [
      {
        "field": "dni",
        "message": "Debe tener 8 dígitos."
      }
    ]
  }
}
```

Los errores de validación pueden incluir `details` con el campo afectado
y el motivo.

## 14. Catálogo de errores

  -------------------------------------------------------------------------------
  Código                                               HTTP Descripción
  ---------------------------- ---------------------------- ---------------------
  `VALIDATION_ERROR`                                    400 Datos faltantes o con
                                                            formato/rango
                                                            inválido

  `UNAUTHENTICATED`                                     401 Token ausente,
                                                            inválido o vencido

  `INVALID_CREDENTIALS`                                 401 Correo o contraseña
                                                            incorrectos, o cuenta
                                                            deshabilitada

  `REFRESH_TOKEN_INVALID`                               401 Refresh token
                                                            inexistente, revocado
                                                            o vencido

  `ACCESS_DENIED`                                       403 El rol no permite la
                                                            operación o se
                                                            consulta información
                                                            ajena

  `PATIENT_NOT_FOUND`                                   404 El usuario aún no
                                                            registró perfil de
                                                            paciente

  `DOCTOR_NOT_FOUND`                                    404 El doctor no existe

  `APPOINTMENT_NOT_FOUND`                               404 La cita no existe o
                                                            no pertenece al
                                                            paciente

  `EMAIL_ALREADY_EXISTS`                                409 El correo ya está
                                                            registrado

  `DNI_ALREADY_EXISTS`                                  409 El DNI ya está
                                                            registrado

  `PATIENT_PROFILE_EXISTS`                              409 El usuario ya tiene
                                                            perfil de paciente

  `PATIENT_PROFILE_REQUIRED`                            409 Se requiere perfil de
                                                            paciente para
                                                            reservar

  `DOCTOR_INACTIVE`                                     409 El doctor está
                                                            inactivo

  `SLOT_UNAVAILABLE`                                    409 El horario ya está
                                                            ocupado por una cita
                                                            o reserva vigente

  `PATIENT_SLOT_CONFLICT`                               409 El paciente ya tiene
                                                            cita o reserva válida
                                                            en ese horario

  `RESERVATION_EXPIRED`                                 409 La reserva venció
                                                            antes de confirmarse

  `INVALID_STATE_TRANSITION`                            409 El estado actual no
                                                            permite la operación

  `CANCELLATION_TOO_LATE`                               409 Faltan menos de 24
                                                            horas para la cita

  `INVALID_SLOT`                                        422 La hora no cumple las
                                                            reglas de agenda

  `INTERNAL_ERROR`                                      500 Error inesperado del
                                                            servidor
  -------------------------------------------------------------------------------

Para evitar revelar la existencia de citas ajenas, una cita inexistente
o que pertenece a otro paciente responde `404 APPOINTMENT_NOT_FOUND`.

## 15. Modelo de datos

### Entidades principales

  -----------------------------------------------------------------------
  Tabla                               Propósito
  ----------------------------------- -----------------------------------
  `users`                             Cuentas de acceso, correo, hash de
                                      contraseña, rol y estado

  `refresh_tokens`                    Huellas de refresh tokens,
                                      vencimiento y revocación

  `patients`                          Datos personales y vínculo único
                                      con la cuenta

  `doctors`                           Datos del doctor, especialidad y
                                      estado

  `doctor_schedules`                  Horarios de atención por día

  `appointments`                      Reservas temporales y citas
                                      confirmadas en una sola entidad

  `appointment_status_history`        Historial de cambios de estado;
                                      tabla opcional para el MVP
  -----------------------------------------------------------------------

### Relaciones

-   `users` 1:1 `patients`.
-   `users` 1:N `refresh_tokens`.
-   `patients` 1:N `appointments`.
-   `doctors` 1:N `appointments`.
-   `doctors` 1:N `doctor_schedules`.
-   `appointments` 1:N `appointment_status_history` (si se incorpora la
    tabla opcional).
-   `users` 1:N `appointments` mediante `cancelled_by`.

### Campos relevantes

**`users`**

`id`, `email`, `password_hash`, `role`, `enabled`, `created_at`.

**`refresh_tokens`**

`id`, `user_id`, `token_hash`, `expires_at`, `revoked`, `created_at`.

**`patients`**

`id`, `user_id`, `dni`, `first_name`, `last_name`, `phone`,
`created_at`.

**`doctors`**

`id`, `first_name`, `last_name`, `specialty`, `active`, `created_at`.

**`doctor_schedules`**

`id`, `doctor_id`, `day_of_week`, `start_time`, `end_time`,
`consultation_duration`, `slot_interval`, `active`.

**`appointments`**

`id`, `patient_id`, `doctor_id`, `start_at`, `end_at`, `status`,
`expires_at`, `created_at`, `confirmed_at`, `cancelled_at`,
`cancelled_by`, `is_active_slot`.

**`appointment_status_history` (opcional)**

`id`, `appointment_id`, `from_status`, `to_status`, `changed_by`,
`changed_at`.

### Decisiones de persistencia

-   Una sola tabla `appointments` representa tanto reservas como citas.
-   La reserva se identifica por el estado `RESERVADA`; al confirmarse
    solo cambia el estado.
-   Los identificadores principales son `BIGINT` autoincrementales.
-   Motor MySQL: InnoDB.
-   Codificación: `utf8mb4`.
-   Las fechas se almacenan bajo una zona horaria configurada
    (`America/Lima`) y la API las expone con desplazamiento.
-   Las contraseñas nunca se guardan en texto plano.
-   Los refresh tokens se almacenan mediante su huella, no como
    credenciales en claro.

## 16. Integridad y concurrencia

La integridad no debe depender únicamente de que el frontend o el modelo
consulten primero la disponibilidad.

### Restricciones e índices definidos

  --------------------------------------------------------------------------------------------------
  Restricción                                                    Propósito
  -------------------------------------------------------------- -----------------------------------
  `UNIQUE (patients.dni)`                                        Evitar pacientes duplicados

  `UNIQUE (patients.user_id)`                                    Un perfil de paciente por cuenta

  `UNIQUE (doctor_schedules.doctor_id, day_of_week)`             Un rango de atención por doctor y
                                                                 día

  `UNIQUE (appointments.doctor_id, start_at, is_active_slot)`    Evitar dos reservas/citas activas
                                                                 para el mismo doctor y hora

  `UNIQUE (appointments.patient_id, start_at, is_active_slot)`   Evitar dos reservas/citas activas
                                                                 del mismo paciente a la misma hora

  `INDEX (appointments.status, expires_at)`                      Facilitar la búsqueda de reservas
                                                                 vencidas

  Claves foráneas con `ON DELETE RESTRICT`                       Evitar eliminar doctores o
                                                                 pacientes que tengan citas
  --------------------------------------------------------------------------------------------------

`is_active_slot` es una columna generada y almacenada: vale `1` cuando
el estado es `RESERVADA` o `CONFIRMADA`; para estados `CANCELADA` o
`EXPIRADA` vale `NULL`. Esto permite que los índices únicos bloqueen
únicamente horarios activos.

### Validaciones que corresponden al backend

-   Transiciones permitidas entre estados.
-   Hora exacta de inicio dentro del horario del doctor.
-   Horario del doctor contenido entre 08:00 y 18:00.
-   Propiedad de la cita y aislamiento entre pacientes.
-   Anticipación mínima de 24 horas para cancelar citas confirmadas.
-   Vigencia real de la reserva antes de confirmarla.

Las operaciones críticas deben ser transaccionales y volver a validar
las condiciones para manejar solicitudes concurrentes.

## 17. Funcionalidades fuera del MVP

No forman parte del alcance actual:

-   Pagos y facturación.
-   Gestión de seguros médicos.
-   Reportes estadísticos.
-   Historia clínica electrónica.
-   Recetas y tratamientos.
-   Diagnóstico médico mediante IA.
-   Gestión de vacaciones, feriados y descansos de doctores.
-   Bloqueos manuales de agenda y excepciones por fechas específicas.
-   Persistencia de conversaciones del asistente.
-   Historial de estados `appointment_status_history` (opcional y
    post-MVP).

El sistema no debe almacenar conversaciones con el asistente en el MVP,
con el objetivo de no conservar datos personales innecesarios.

## 18. Criterios de aceptación

El MVP se considera funcional cuando:

-   [ ] Un paciente puede registrarse e iniciar sesión.
-   [ ] El usuario accede a las funciones permitidas según su rol.
-   [ ] El paciente puede acceder a su asistente conversacional.
-   [ ] El asistente puede consultar doctores y disponibilidad.
-   [ ] El paciente puede reservar un horario disponible.
-   [ ] El sistema retiene la reserva durante cinco minutos.
-   [ ] Las reservas vencidas se liberan automáticamente.
-   [ ] El paciente puede confirmar una reserva vigente.
-   [ ] No se puede confirmar una reserva vencida.
-   [ ] El paciente puede cancelar sus propias citas con al menos 24
    horas de anticipación.
-   [ ] La recepcionista puede registrar doctores y consultar pacientes,
    doctores y citas.
-   [ ] Las operaciones están protegidas por autenticación y
    autorización.
-   [ ] No se producen reservas duplicadas ante solicitudes
    concurrentes.
-   [ ] El modelo no puede ejecutar operaciones fuera de las
    herramientas autorizadas ni acceder directamente a MySQL.

## 19. Próximos pasos

Según la ERS aprobada, los siguientes pasos documentales y técnicos son:

1.  Documentar individualmente los casos de uso.
3.  Implementar los módulos del backend respetando las reglas y
    contratos de este documento.
4.  Implementar y probar los contratos REST.
5.  Integrar Azure AI Foundry mediante las herramientas definidas.
6.  Verificar especialmente la concurrencia, expiración de reservas,
    autorización y transiciones de estado.

------------------------------------------------------------------------

## Fuente de requisitos

Este README resume y organiza la **Especificación de Requisitos de
Software (ERS), Asistente Clínico-Administrativo, versión 1.0, estado
aprobado**.
