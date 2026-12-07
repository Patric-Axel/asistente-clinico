# Contratos REST

Base: `/api/v1`

## Índice

| # | Método | Endpoint |
|---|--------|----------|
| 1 | POST | `/api/v1/auth/register` |
| 2 | POST | `/api/v1/auth/login` |
| 3 | POST | `/api/v1/auth/refresh` |
| 4 | POST | `/api/v1/auth/logout` |
| 5 | GET | `/api/v1/patients/dni/{dni}` |
| 6 | GET | `/api/v1/patients/me` |
| 7 | GET | `/api/v1/doctors` |
| 8 | GET | `/api/v1/appointments/availability` |
| 9 | POST | `/api/v1/appointments/reservations` |
| 10 | POST | `/api/v1/appointments/reservations/{id}/confirm` |
| 11 | DELETE | `/api/v1/appointments/reservations/{id}` |
| 12 | GET | `/api/v1/appointments/{id}` |
| 13 | PATCH | `/api/v1/appointments/{id}/cancel` |
| 14 | GET | `/api/v1/admin/patients` |
| 15 | GET | `/api/v1/admin/appointments` |
| 16 | POST | `/api/v1/admin/doctors` |
| 17 | GET | `/api/v1/admin/doctors` |
| 18 | POST | `/api/v1/assistant/messages` |

---

## 1. POST /api/v1/auth/register

**Request**

```json
{
  "email": "juan@gmail.com",
  "dni": "12345678",
  "first_name": "Juan",
  "last_name": "Pérez",
  "phone": "+51987654321",
  "password": "Clave123*",
  "confirm_password": "Clave123*"
}
```

Todos los campos son obligatorios. `email` debe ser válido y tener como
máximo 120 caracteres; `dni` debe contener exactamente 8 dígitos; los
nombres y apellidos deben tener entre 1 y 80 caracteres; `phone` debe
contener entre 7 y 20 caracteres permitidos para teléfono y al menos un
dígito; `password` debe tener entre 8 y 72 caracteres. `confirm_password`
debe coincidir con `password` y no se almacena. La cuenta y el perfil de
paciente se crean juntos con rol `PACIENTE`.

**Response 201**

```json
{
  "user_id": 1,
  "email": "juan@gmail.com",
  "role": "PACIENTE"
}
```

**Errores:** `400 VALIDATION_ERROR`, `409 EMAIL_ALREADY_EXISTS`,
`409 DNI_ALREADY_EXISTS`.

---

## 2. POST /api/v1/auth/login

**Request**

```json
{
  "email": "juan@gmail.com",
  "password": "Clave123*"
}
```

**Response 200**

```json
{
  "access_token": "eyJhbGciOiJIUzI1NiJ9...",
  "refresh_token": "9f2d3c2a...",
  "token_type": "Bearer",
  "expires_in": 900,
  "user": {
    "id": 1,
    "email": "juan@gmail.com",
    "role": "PACIENTE"
  }
}
```

---

## 3. POST /api/v1/auth/refresh

La vigencia máxima del refresh token es configurable y, por defecto, de
30 días (`REFRESH_TOKEN_LIFETIME=30d`). El refresh token no cambia al
renovar el access token.

**Request**

```json
{
  "refresh_token": "9f2d3c2a..."
}
```

**Response 200**

```json
{
  "access_token": "nuevo-jwt",
  "token_type": "Bearer",
  "expires_in": 900
}
```

---

## 4. POST /api/v1/auth/logout

**Autenticación:** requiere `Authorization: Bearer <access_token>`.
El refresh token enviado debe pertenecer al usuario autenticado.

**Request**

```json
{
  "refresh_token": "9f2d3c2a..."
}
```

**Response 204**

Sin contenido. El refresh token queda revocado; el access token conserva
su vigencia máxima de 15 minutos.

---

## 5. GET /api/v1/patients/dni/{dni}

**Response 200**

```json
{
  "registered": true,
  "patient": {
    "id": 1,
    "dni": "12345678",
    "first_name": "Juan",
    "last_name": "Perez",
    "phone": "+51999888777",
    "created_at": "2026-12-01T10:00:00-05:00"
  }
}
```

**Cuando no existe**

```json
{
  "registered": false
}
```

---

## 6. GET /api/v1/patients/me

**Response 200**

```json
{
  "id": 1,
  "dni": "12345678",
  "first_name": "Juan",
  "last_name": "Perez",
  "phone": "+51999888777",
  "created_at": "2026-12-01T10:00:00-05:00"
}
```

---

## 7. GET /api/v1/doctors

Lista únicamente doctores activos. Requiere autenticación de paciente.

**Response 200**

```json
{
  "doctors": [
    {
      "id": 1,
      "first_name": "Carlos",
      "last_name": "Mendoza",
      "specialty": "Cardiologia",
      "schedules": [
        {
          "day_of_week": "MONDAY",
          "start_time": "08:00",
          "end_time": "13:00"
        },
        {
          "day_of_week": "WEDNESDAY",
          "start_time": "08:00",
          "end_time": "13:00"
        }
      ]
    }
  ]
}
```

---

## 8. GET /api/v1/appointments/availability

**Query Params**

```http
/api/v1/appointments/availability?doctor_id=1&date=2026-12-07
```

**Response 200**

```json
{
  "doctor_id": 1,
  "date": "2026-12-07",
  "available_slots": [
    "08:00",
    "09:00",
    "11:00",
    "12:00"
  ]
}
```

---

## 9. POST /api/v1/appointments/reservations

**Request**

```json
{
  "doctor_id": 1,
  "date": "2026-12-07",
  "time": "09:00"
}
```

**Response 201**

```json
{
  "appointment_id": 1024,
  "doctor_id": 1,
  "status": "RESERVADA",
  "start_at": "2026-12-07T09:00:00-05:00",
  "end_at": "2026-12-07T09:45:00-05:00",
  "expires_at": "2026-12-01T10:35:00-05:00"
}
```

---

## 10. POST /api/v1/appointments/reservations/{id}/confirm

**Request:** Sin body.

**Response 200**

```json
{
  "appointment_id": 1024,
  "status": "CONFIRMADA",
  "doctor_id": 1,
  "start_at": "2026-12-07T09:00:00-05:00",
  "end_at": "2026-12-07T09:45:00-05:00",
  "confirmed_at": "2026-12-01T10:33:00-05:00"
}
```

---

## 11. DELETE /api/v1/appointments/reservations/{id}

**Response 200**

```json
{
  "appointment_id": 1025,
  "status": "CANCELADA",
  "cancelled_at": "2026-12-01T10:31:12-05:00"
}
```

---

## 12. GET /api/v1/appointments/{id}

Consultar una cita o reserva del paciente autenticado.

**Request**

```http
GET /api/v1/appointments/1024
Authorization: Bearer <access_token>
```

**Response 200**

```json
{
  "appointment_id": 1024,
  "status": "CONFIRMADA",
  "doctor": {
    "id": 1,
    "first_name": "Carlos",
    "last_name": "Mendoza",
    "specialty": "Cardiologia"
  },
  "start_at": "2026-12-07T09:00:00-05:00",
  "end_at": "2026-12-07T09:45:00-05:00",
  "expires_at": null,
  "created_at": "2026-12-01T10:30:00-05:00",
  "confirmed_at": "2026-12-01T10:33:00-05:00",
  "cancelled_at": null
}
```

**Error**

```json
{
  "success": false,
  "error": {
    "code": "APPOINTMENT_NOT_FOUND",
    "message": "La cita no existe."
  }
}
```

---

## 13. PATCH /api/v1/appointments/{id}/cancel

Cancelar una cita confirmada con al menos 24 horas de anticipación.

**Request**

```http
PATCH /api/v1/appointments/1024/cancel
Authorization: Bearer <access_token>
```

Sin body.

**Response 200**

```json
{
  "appointment_id": 1024,
  "status": "CANCELADA",
  "cancelled_at": "2026-12-05T11:20:00-05:00"
}
```

**Error (menos de 24 horas)**

```json
{
  "success": false,
  "error": {
    "code": "CANCELLATION_TOO_LATE",
    "message": "Ya no es posible cancelar la cita."
  }
}
```

---

## 14. GET /api/v1/admin/patients

Listar pacientes registrados.

**Request**

```http
GET /api/v1/admin/patients?page=0&size=20
Authorization: Bearer <access_token>
```

**Con filtro DNI**

```http
GET /api/v1/admin/patients?dni=12345678
```

**Response 200**

```json
{
  "content": [
    {
      "id": 1,
      "dni": "12345678",
      "first_name": "Juan",
      "last_name": "Perez",
      "phone": "+51999888777",
      "created_at": "2026-12-01T10:00:00-05:00"
    },
    {
      "id": 2,
      "dni": "87654321",
      "first_name": "Maria",
      "last_name": "Lopez",
      "phone": "+51988777666",
      "created_at": "2026-12-02T09:15:00-05:00"
    }
  ],
  "page": 0,
  "size": 20,
  "total_elements": 2,
  "total_pages": 1
}
```

---

## 15. GET /api/v1/admin/appointments

Listado administrativo de citas y reservas.

**Request**

```http
GET /api/v1/admin/appointments?page=0&size=20
Authorization: Bearer <access_token>
```

**Ejemplo con filtros**

```http
GET /api/v1/admin/appointments?doctor_id=1&status=CONFIRMADA
```

**Filtros soportados**

| Parámetro | Tipo |
|-----------|------|
| page | integer |
| size | integer |
| doctor_id | long |
| patient_id | long |
| status | string |
| date_from | date |

**Response 200**

```json
{
  "content": [
    {
      "appointment_id": 1024,
      "patient": {
        "id": 1,
        "dni": "12345678",
        "first_name": "Juan",
        "last_name": "Perez"
      },
      "doctor": {
        "id": 1,
        "first_name": "Carlos",
        "last_name": "Mendoza"
      },
      "status": "CONFIRMADA",
      "start_at": "2026-12-07T09:00:00-05:00",
      "end_at": "2026-12-07T09:45:00-05:00",
      "created_at": "2026-12-01T10:30:00-05:00"
    }
  ],
  "page": 0,
  "size": 20,
  "total_elements": 1,
  "total_pages": 1
}
```

---

## 16. POST /api/v1/admin/doctors

Registrar doctor con horario y especialidad.

**Request**

```json
{
  "first_name": "Carlos",
  "last_name": "Mendoza",
  "specialty": "Cardiologia",
  "schedules": [
    {
      "day_of_week": "MONDAY",
      "start_time": "08:00",
      "end_time": "13:00"
    },
    {
      "day_of_week": "WEDNESDAY",
      "start_time": "08:00",
      "end_time": "13:00"
    }
  ]
}
```

**Validaciones**

- `first_name`, `last_name` y `specialty` son obligatorios y admiten hasta 80 caracteres.
- Debe enviarse al menos un horario y cada día de la semana puede aparecer una sola vez.
- `start_time` debe ser igual o posterior a `08:00`; `end_time` debe ser igual o anterior a `18:00` y posterior a `start_time`.
- Los errores de validación responden HTTP 400 con el formato estándar `VALIDATION_ERROR`.

**Response 201**

```json
{
  "id": 1,
  "first_name": "Carlos",
  "last_name": "Mendoza",
  "specialty": "Cardiologia",
  "active": true,
  "schedules": [
    {
      "id": 10,
      "day_of_week": "MONDAY",
      "start_time": "08:00",
      "end_time": "13:00",
      "consultation_duration": 45,
      "slot_interval": 60,
      "active": true
    },
    {
      "id": 11,
      "day_of_week": "WEDNESDAY",
      "start_time": "08:00",
      "end_time": "13:00",
      "consultation_duration": 45,
      "slot_interval": 60,
      "active": true
    }
  ],
  "created_at": "2026-12-01T10:00:00-05:00"
}
```

---

## 17. GET /api/v1/admin/doctors

Listado administrativo de doctores, incluidos los inactivos salvo que se solicite `active=true`.

**Request**

```http
GET /api/v1/admin/doctors?page=0&size=20
Authorization: Bearer <access_token>
```

**Filtrar activos**

```http
GET /api/v1/admin/doctors?active=true
```

**Response 200**

```json
{
  "content": [
    {
      "id": 1,
      "first_name": "Carlos",
      "last_name": "Mendoza",
      "specialty": "Cardiologia",
      "active": true,
      "schedules": [
        {
          "id": 10,
          "day_of_week": "MONDAY",
          "start_time": "08:00",
          "end_time": "13:00",
          "consultation_duration": 45,
          "slot_interval": 60,
          "active": true
        },
        {
          "id": 11,
          "day_of_week": "WEDNESDAY",
          "start_time": "08:00",
          "end_time": "13:00",
          "consultation_duration": 45,
          "slot_interval": 60,
          "active": true
        }
      ]
    }
  ],
  "page": 0,
  "size": 20,
  "total_elements": 1,
  "total_pages": 1
}
```

---

## 18. POST /api/v1/assistant/messages

**Autenticación:** requiere `Authorization: Bearer <access_token>`.

El cliente conserva los mensajes recientes de la sesión y los envía en orden
cronológico junto con el mensaje actual. La conversación no se persiste en el
backend ni en el proveedor. Al cerrar o reiniciar la sesión, el cliente
descarta el contexto.

**Request**

```json
{
  "messages": [
    {"role": "user", "content": "¿Cuál es mi última cita?"},
    {"role": "assistant", "content": "Voy a consultar tus citas."},
    {"role": "user", "content": "¿Y cuándo es?"}
  ]
}
```

**Response 200**

```json
{
  "response": "Tu última cita es el 7 de diciembre a las 09:00."
}
```

Las herramientas obtienen la identidad del usuario o paciente exclusivamente
del JWT autenticado; nunca aceptan identificadores de identidad desde los
mensajes ni desde argumentos generados por el modelo. Para consultar citas y
otros datos vigentes, el asistente debe usar las herramientas autorizadas que
consultan la fuente de datos. El historial aporta contexto conversacional,
pero no autoriza operaciones ni es fuente de verdad.

---

## Formato de Error Estándar

```json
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

---

## Datos de ejemplo comunes

Los ejemplos comparten el mismo conjunto de datos para mantener la coherencia entre contratos:

- **Paciente:** id `1`, DNI `12345678`, Juan Perez (`juan@gmail.com`).
- **Doctor:** id `1`, Carlos Mendoza, Cardiologia, atiende lunes y miércoles de 08:00 a 13:00 (consulta de 45 min, intervalo de 60 min).
- **Cita:** id `1024`, lunes `2026-12-07` de 09:00 a 09:45. Se reserva a las 10:30, vence a las 10:35 y se confirma a las 10:33 del `2026-12-01`.
- **Reserva cancelada (contrato 11):** id `1025`, distinta de la 1024 porque esa se confirma en el contrato 10.

## Notas

- Los contratos 5, 6 y 7 solo muestran response; el 11 no indica si lleva body.
- Solo los contratos 12 y 13 muestran errores específicos, además del formato de error estándar.
