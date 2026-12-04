import { API_BASE_URL } from '../config';

/** Error normalizado de la API según el envelope definido en backend/Contratos_Rest.md. */
export class ApiError extends Error {
  constructor(status, code, message, details = []) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.code = code;
    this.details = details;
  }
}

let getToken = () => null;
let refreshSession = null;

/** AuthContext registra aquí cómo obtener el access token y cómo renovar la sesión. */
export function configureHttp({ getToken: gt, refresh }) {
  getToken = gt ?? (() => null);
  refreshSession = refresh ?? null;
}

export function getAccessToken() {
  return getToken();
}

function buildUrl(path, params) {
  const base = API_BASE_URL + path;
  if (!params) return base;
  const qs = new URLSearchParams();
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') qs.append(key, value);
  });
  const text = qs.toString();
  return text ? `${base}?${text}` : base;
}

async function toApiError(response) {
  let data = null;
  try {
    data = await response.json();
  } catch {
    /* respuesta sin cuerpo JSON */
  }
  return new ApiError(
    response.status,
    data?.error?.code ?? data?.code ?? 'UNKNOWN_ERROR',
    data?.error?.message ?? data?.message ?? 'Ocurrió un error inesperado.',
    data?.error?.details ?? data?.details ?? [],
  );
}

/**
 * Envía la solicitud con el access token (Bearer). `credentials: 'include'` permite que el
 * navegador envíe la cookie del refresh token. Ante un 401 intenta renovar la sesión una vez.
 */
export async function request(method, path, { body, params, auth = true, retry = true } = {}) {
  const headers = { Accept: 'application/json' };
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  const token = auth ? getToken() : null;
  if (token) headers.Authorization = `Bearer ${token}`;

  let response;
  try {
    response = await fetch(buildUrl(path, params), {
      method,
      headers,
      credentials: 'include',
      body: body !== undefined ? JSON.stringify(body) : undefined,
    });
  } catch {
    throw new ApiError(0, 'NETWORK_ERROR', 'No se pudo conectar con el servidor.');
  }

  if (response.status === 401 && auth && retry && refreshSession) {
    const newToken = await refreshSession();
    if (newToken) return request(method, path, { body, params, auth, retry: false });
  }
  if (!response.ok) throw await toApiError(response);
  if (response.status === 204) return null;
  return response.json();
}

export const http = {
  get: (path, options) => request('GET', path, options),
  post: (path, options) => request('POST', path, options),
  patch: (path, options) => request('PATCH', path, options),
  delete: (path, options) => request('DELETE', path, options),
};
