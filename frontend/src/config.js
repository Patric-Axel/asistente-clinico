// Configuración del entorno (ver .env.example)
export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? '/api/v1';
// Por defecto se usan datos simulados; con VITE_USE_MOCKS=false se usa el backend real.
export const USE_MOCKS = import.meta.env.VITE_USE_MOCKS !== 'false';
