import { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState } from 'react';
import { api } from '../api';
import { configureHttp } from '../api/httpClient';
import { decodeJwt } from './jwt';

const AuthContext = createContext(null);

// El access token dura 15 minutos: se renueva 60 s antes de vencer.
const RENEW_MARGIN_SECONDS = 60;

export function AuthProvider({ children }) {
  // status: 'loading' (recuperando sesión) | 'authenticated' | 'anonymous'
  const [session, setSession] = useState({ status: 'loading', role: null, userId: null });
  const tokenRef = useRef(null); // el access token vive solo en memoria
  const refreshTokenRef = useRef(null); // el contrato entrega el refresh token en JSON
  const timerRef = useRef(null);
  const renewRef = useRef(null);
  const renewPromiseRef = useRef(null);

  const clearSession = useCallback(() => {
    clearTimeout(timerRef.current);
    tokenRef.current = null;
    refreshTokenRef.current = null;
    api.auth.clearStoredRefreshToken?.();
    setSession({ status: 'anonymous', role: null, userId: null });
  }, []);

  const applyToken = useCallback((accessToken, expiresIn, role, userId) => {
    tokenRef.current = accessToken;
    const claims = decodeJwt(accessToken);
    setSession({ status: 'authenticated', role: role ?? claims?.role ?? null, userId: userId ?? claims?.sub ?? null });
    clearTimeout(timerRef.current);
    timerRef.current = setTimeout(
      () => renewRef.current?.(),
      Math.max((expiresIn - RENEW_MARGIN_SECONDS) * 1000, 5000),
    );
  }, []);

  /** Renueva el access token usando el refresh token guardado en memoria. */
  const renew = useCallback(async () => {
    if (!refreshTokenRef.current) {
      clearSession();
      return null;
    }
    if (renewPromiseRef.current) return renewPromiseRef.current;

    const pending = (async () => {
      try {
        const { accessToken, expiresIn } = await api.auth.refresh(refreshTokenRef.current);
        applyToken(accessToken, expiresIn);
        return accessToken;
      } catch {
        clearSession();
        return null;
      } finally {
        renewPromiseRef.current = null;
      }
    })();
    renewPromiseRef.current = pending;
    return pending;
  }, [applyToken, clearSession]);
  renewRef.current = renew;

  useEffect(() => {
    configureHttp({ getToken: () => tokenRef.current, refresh: () => renewRef.current() });
    // Solo el mock puede recuperar un refresh token local. El backend entrega el suyo
    // en la respuesta de login y no define una cookie para restaurar la sesión real.
    refreshTokenRef.current = api.auth.getStoredRefreshToken?.() ?? null;
    if (refreshTokenRef.current) renew();
    else setSession({ status: 'anonymous', role: null, userId: null });
    return () => clearTimeout(timerRef.current);
  }, [renew]);

  const login = useCallback(async (email, password) => {
    const { accessToken, refreshToken, expiresIn, role, userId } = await api.auth.login({ email, password });
    refreshTokenRef.current = refreshToken ?? null;
    applyToken(accessToken, expiresIn, role, userId);
    return role;
  }, [applyToken]);

  const logout = useCallback(async () => {
    try {
      await api.auth.logout(refreshTokenRef.current);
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
