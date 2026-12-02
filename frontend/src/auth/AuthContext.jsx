import { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState } from 'react';
import { api } from '../api';
import { configureHttp } from '../api/httpClient';
import { decodeJwt } from './jwt';

const AuthContext = createContext(null);

// El access token dura 15 minutos: se renueva solo, 60 s antes de vencer, hasta cerrar sesión.
const RENEW_MARGIN_SECONDS = 60;

export function AuthProvider({ children }) {
  // status: 'loading' (recuperando sesión) | 'authenticated' | 'anonymous'
  const [session, setSession] = useState({ status: 'loading', role: null, userId: null });
  const tokenRef = useRef(null); // el access token vive solo en memoria
  const timerRef = useRef(null);
  const renewRef = useRef(null);

  const clearSession = useCallback(() => {
    clearTimeout(timerRef.current);
    tokenRef.current = null;
    setSession({ status: 'anonymous', role: null, userId: null });
  }, []);

  const applyToken = useCallback((accessToken, expiresIn, role) => {
    tokenRef.current = accessToken;
    const claims = decodeJwt(accessToken);
    setSession({ status: 'authenticated', role: role ?? claims?.role ?? null, userId: claims?.sub ?? null });
    clearTimeout(timerRef.current);
    timerRef.current = setTimeout(() => renewRef.current?.(), Math.max((expiresIn - RENEW_MARGIN_SECONDS) * 1000, 5000));
  }, []);

  /** Renueva el access token con el refresh token (cookie). Devuelve el nuevo token o null. */
  const renew = useCallback(async () => {
    try {
      const { accessToken, expiresIn } = await api.auth.refresh();
      applyToken(accessToken, expiresIn);
      return accessToken;
    } catch {
      clearSession();
      return null;
    }
  }, [applyToken, clearSession]);
  renewRef.current = renew;

  useEffect(() => {
    configureHttp({ getToken: () => tokenRef.current, refresh: () => renewRef.current() });
    renew(); // al cargar o recargar la página recupera la sesión desde la cookie
    return () => clearTimeout(timerRef.current);
  }, [renew]);

  const login = useCallback(
    async (email, password) => {
      const { accessToken, expiresIn, role } = await api.auth.login({ email, password });
      applyToken(accessToken, expiresIn, role);
      return role;
    },
    [applyToken],
  );

  const logout = useCallback(async () => {
    try {
      await api.auth.logout();
    } finally {
      clearSession();
    }
  }, [clearSession]);

  const value = useMemo(
    () => ({ ...session, login, logout, register: api.auth.register }),
    [session, login, logout],
  );
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth debe usarse dentro de <AuthProvider>');
  return ctx;
}

export const HOME_BY_ROLE = {
  PACIENTE: '/paciente/chat',
  RECEPCIONISTA: '/recepcion/doctores',
};
