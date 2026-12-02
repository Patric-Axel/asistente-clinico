// Utilidades para leer los claims del JWT en el frontend (no valida la firma: eso lo hace el backend).
function base64UrlEncode(text) {
  return btoa(text).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
}

function base64UrlDecode(text) {
  const padded = text.replace(/-/g, '+').replace(/_/g, '/').padEnd(Math.ceil(text.length / 4) * 4, '=');
  return atob(padded);
}

export function decodeJwt(token) {
  try {
    return JSON.parse(base64UrlDecode(token.split('.')[1]));
  } catch {
    return null;
  }
}

/** JWT falso (sin firma real) para el modo de datos simulados. Claims: sub, role, exp. */
export function createMockJwt({ sub, role }, expiresInSeconds = 900) {
  const header = base64UrlEncode(JSON.stringify({ alg: 'none', typ: 'JWT' }));
  const exp = Math.floor(Date.now() / 1000) + expiresInSeconds;
  const payload = base64UrlEncode(JSON.stringify({ sub: String(sub), role, exp }));
  return `${header}.${payload}.mock`;
}
