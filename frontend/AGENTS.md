# Guía del frontend

## Estructura del proyecto

Frontend React con Vite. El código está en `src/`, separado en `api`, `auth`, `components`, `hooks`, `layouts`, `pages` y `routes`. Las pruebas de interfaz usan Vitest y Testing Library. Los recursos públicos se ubican en `public/`.

## Contratos y responsabilidades

Antes de implementar o modificar una función, consulta `README.md` de este directorio y los documentos autoritativos `../backend/README.md` y `../backend/Contratos_Rest.md`. Respeta rutas, métodos HTTP, campos, roles, respuestas y errores definidos por el backend. El backend es la autoridad para autenticar, autorizar, validar reglas de negocio y persistir datos; la interfaz solo presenta funciones, coordina llamadas y mejora la experiencia del usuario. Los mocks deben reflejar los contratos y no establecer reglas diferentes.

No cambies contratos del backend desde el frontend. Si una función necesaria no tiene contrato, registra el punto pendiente y evita inventar un endpoint. Mantén `README.md` de frontend centrado en configuración, arquitectura, rutas y responsabilidades del cliente.

## Desarrollo y comandos

Ejecuta los comandos desde `frontend/`:

- `npm run dev`: inicia Vite.
- `npm test`: ejecuta Vitest.
- `npm run build`: genera el bundle de producción.

Usa `.env.example` como referencia de configuración. No incluyas secretos, tokens reales ni datos personales en el repositorio.

## Estilo y pruebas

Conserva las convenciones del código cercano: componentes React en PascalCase, funciones y variables en camelCase, y módulos ES. Mantén separadas la presentación, el acceso a API y la sesión. Añade o ajusta pruebas de interfaz o de lógica cuando se cambie comportamiento, siguiendo las herramientas ya configuradas en el proyecto.

## Flujo de trabajo y aprobación

Trabaja una función por vez: describe primero el comportamiento esperado, implementa el cambio acotado y verifica el resultado con las comprobaciones apropiadas. Presenta el cambio al usuario y solicita confirmación antes de iniciar el siguiente paso funcional. Si una comprobación falla, corrige la causa y vuelve a verificar antes de presentar el resultado.

## Registro de tareas

Documenta las tareas asistidas por IA en `log-ia.md`, incluyendo título, fecha y hora, detalle, prompt del usuario, propuesta, decisión del usuario y resultado logrado. No registres credenciales ni datos personales sensibles.
