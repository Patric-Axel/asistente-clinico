# Frontend · Asistente Clínico-Administrativo

React + Vite. Tarea S1-05: estructura base, rutas por rol, cliente HTTP y datos simulados según los contratos de `BACKEND_SPEC.md` (sección 8).

## Requisitos
- Node.js 20 o superior y npm.

## Comandos
```bash
npm install     # instala dependencias
npm run dev     # servidor de desarrollo en http://localhost:5173
npm test        # pruebas (Vitest + Testing Library)
npm run build   # compilación de producción en dist/
```

## Datos simulados y backend real
Por defecto la aplicación usa **datos simulados** (`src/api/mockApi.js`). Copia `.env.example` a `.env` para cambiarlo:

| Variable | Valor | Efecto |
|---|---|---|
| `VITE_USE_MOCKS` | `true` (por defecto) | Usa `mockApi`: datos en memoria con las mismas reglas del backend |
| `VITE_USE_MOCKS` | `false` | Usa `realApi`: llama al backend en `VITE_API_BASE_URL` |
| `VITE_API_BASE_URL` | `/api/v1` | En desarrollo, Vite redirige `/api` a `http://localhost:8080` (`vite.config.js`) |

Las pantallas importan solo `api` (`src/api/index.js`); no saben cuál de las dos se usa.

**Usuarios de prueba (solo con datos simulados):** `paciente@demo.com` y `recepcion@demo.com`, clave `Clave123*`.

## Estructura
```
src/
├── api/
│   ├── httpClient.js   fetch con Bearer, cookie (credentials: include), ApiError y reintento tras 401
│   ├── realApi.js      un método por endpoint de BACKEND_SPEC.md
│   ├── mockApi.js      misma interfaz, datos en memoria y reglas de negocio simuladas
│   └── index.js        elige realApi o mockApi según VITE_USE_MOCKS
├── auth/
│   ├── AuthContext.jsx sesión: access token solo en memoria, recuperación al recargar, renovación automática
│   └── jwt.js          lectura de claims (role, sub)
├── routes/             AppRoutes y ProtectedRoute (guardia por rol)
├── layouts/            PatientLayout y ReceptionLayout
├── pages/              login, registro, 403, 404, patient/*, reception/*
├── hooks/useAsync.js   carga de datos con estados loading/error
└── components/         AsyncView y utilidades de formato
```

## Rutas
| Ruta | Acceso |
|---|---|
| `/login`, `/registro` | Público |
| `/paciente/chat`, `/paciente/doctores`, `/paciente/perfil` | PACIENTE |
| `/recepcion/doctores`, `/recepcion/pacientes`, `/recepcion/citas` | RECEPCIONISTA |
| `/403` | Rol sin permiso para la ruta pedida |

`/` redirige a la interfaz del rol. Sin sesión, las rutas protegidas llevan al login y, al ingresar, se vuelve a la ruta pedida.

## Autenticación (según BACKEND_SPEC.md)
- El **access token** (JWT, 15 minutos) vive solo en memoria; nunca en `localStorage`.
- El **refresh token** viaja en una cookie `HttpOnly`: el frontend no lo ve. `POST /auth/refresh` y `/auth/logout` se llaman sin cuerpo.
- Se renueva el access token automáticamente 60 s antes de vencer, y al recargar la página se recupera la sesión con `/auth/refresh`.
- Con datos simulados, la cookie se imita con una clave en `localStorage` (`mock_refresh_session`).

## Fuera de esta tarea (semana 2)
- Interfaz del chat del paciente (S2-10): `ChatPage` es un marcador.
- Formulario para registrar doctores y listas con paginación y filtros (S2-11): hoy las listas muestran la primera página.
- El endpoint del chat aún no está decidido (BACKEND_SPEC.md, sección 14).
