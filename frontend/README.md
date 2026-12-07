# Frontend · Asistente Clínico-Administrativo

Aplicación web en React y Vite para pacientes y personal de recepción. Este frontend presenta las funciones disponibles y consume la API definida por el backend; no autentica usuarios, autoriza operaciones, aplica reglas de negocio ni persiste los datos por cuenta propia.

## Responsabilidades

- **Frontend:** pantallas, navegación, validaciones de experiencia de usuario, envío de solicitudes a la API y presentación de sus resultados. Los mocks permiten desarrollar la interfaz sin depender del backend.
- **Backend:** autoridad para autenticar y autorizar, validar reglas de negocio, proteger datos y persistir cambios. Los contratos vigentes están en [`backend/README.md`](../backend/README.md) y [`backend/Contratos_Rest.md`](../backend/Contratos_Rest.md).

El frontend debe respetar los roles `PACIENTE` y `RECEPCIONISTA` para organizar la experiencia, pero las rutas protegidas en el cliente no sustituyen la autorización del backend.

## Requisitos y comandos

- Node.js 20 o superior y npm.

```bash
npm install
npm run dev
npm test
npm run build
```

## API real y mocks

Por defecto, la aplicación usa datos simulados desde `src/api/mockApi.js`. Configura `frontend/.env` a partir de `.env.example`:

| Variable | Valor por defecto | Efecto |
|---|---|---|
| `VITE_USE_MOCKS` | `true` | Usa la implementación simulada. |
| `VITE_USE_MOCKS` | `false` | Usa el backend para autenticación, doctores y chat; las funciones sin endpoint implementado muestran un estado no disponible. |
| `VITE_API_BASE_URL` | `/api/v1` | Prefijo de API; Vite redirige `/api` al backend local en el puerto 8080. |

Las páginas consumen la interfaz compartida por `src/api/index.js`, sin acoplarse a la implementación real o simulada. Al usar el backend, se activan autenticación, listado/registro administrativo de doctores, listado de doctores activos y `POST /assistant/messages`. Los adaptadores de pacientes y citas se conservan en `realApi`, pero no envían solicitudes hasta que el backend implemente esas rutas. El historial del chat vive en memoria de la pantalla, se envía con cada mensaje y se descarta al reiniciar la conversación o salir de ella. En este momento, el asistente solo tiene habilitada la herramienta para listar doctores; no gestiona pacientes ni citas. Los mocks son datos de desarrollo y no reemplazan la validación del backend.

**Cuentas de demostración con mocks:** `paciente@demo.com` y `recepcion@demo.com`, contraseña `Clave123*`.

## Autenticación y contratos

La API base es `/api/v1`. Los endpoints y esquemas completos se mantienen en `backend/Contratos_Rest.md`; el frontend no debe redefinirlos en este documento.

- El login envía `email` y `password` a `POST /auth/login`. La respuesta incluye `access_token`, `refresh_token`, `expires_in` y el usuario con su rol.
- El registro público envía `email`, `dni`, `first_name`, `last_name`, `phone`, `password` y `confirm_password` a `POST /auth/register`; la confirmación se valida y no se almacena. El backend crea la cuenta y su perfil de paciente con rol `PACIENTE`.
- El `access_token` y el `refresh_token` del backend real se conservan solo en memoria; ninguno se guarda en `localStorage` ni en `sessionStorage`.
- Según el contrato actual, `POST /auth/refresh` recibe `{ "refresh_token": "..." }`. El refresh token no cambia al renovar el access token; su vigencia predeterminada es de 30 días.
- La renovación automática solicita un nuevo access token 60 segundos antes de su expiración. Si la renovación falla, se cierra la sesión local. Al recargar la aplicación en modo backend real, se requiere iniciar sesión de nuevo porque el contrato no define una cookie ni otro mecanismo de restauración del refresh token.
- `POST /auth/logout` requiere el access token en `Authorization: Bearer ...` y el refresh token en el cuerpo; responde `204 No Content`.
- Los errores siguen el formato común documentado por el backend (`success: false`, `error.code`, `error.message` y, opcionalmente, `error.details`). La presentación de errores no sustituye las validaciones del servidor.

En modo mock, el refresh token se simula localmente para poder representar la renovación y recuperación de sesión. Esa persistencia es exclusiva del entorno simulado; el modo real mantiene ambos tokens en memoria y sigue el contrato HTTP del backend.

## Rutas de la aplicación

| Ruta | Rol |
|---|---|
| `/login`, `/registro` | Público |
| `/paciente/chat`, `/paciente/doctores`, `/paciente/perfil` | `PACIENTE` |
| `/recepcion/doctores`, `/recepcion/pacientes`, `/recepcion/citas` | `RECEPCIONISTA` |
| `/403` | Usuario autenticado sin acceso a la ruta |

`/` dirige al área correspondiente al rol. Al intentar abrir una ruta protegida sin sesión, se redirige a login y luego se regresa a la ruta solicitada.

## Estructura

```text
src/
├── api/          cliente HTTP, adaptadores real/mock y selector
├── auth/         contexto de sesión y lectura de claims JWT
├── routes/       rutas de aplicación y protección por rol
├── layouts/      áreas de paciente y recepción
├── pages/        pantallas públicas y por rol
├── hooks/        utilidades para carga asíncrona
└── components/  componentes compartidos y formato
```

## Alcance de esta interfaz

Las pantallas de paciente y recepción se alimentan de mocks cuando `VITE_USE_MOCKS=true`. Las tools de la conversación y la gestión avanzada de listados quedan sujetas al alcance implementado por el backend; el frontend no debe inventar endpoints para cubrir funciones aún no disponibles.
