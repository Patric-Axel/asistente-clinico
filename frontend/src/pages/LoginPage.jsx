import { useState } from 'react';
import { Link, Navigate, useLocation } from 'react-router-dom';
import { HOME_BY_ROLE, useAuth } from '../auth/AuthContext';
import { USE_MOCKS } from '../config';

export default function LoginPage() {
  const { status, role, login } = useAuth();
  const location = useLocation();
  const [form, setForm] = useState({ email: '', password: '' });
  const [error, setError] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  // Con sesión iniciada vuelve a la ruta que intentaba abrir; si no había, va a la interfaz de su rol.
  // Si el rol no puede entrar a esa ruta, el guardia (ProtectedRoute) muestra "Acceso denegado".
  if (status === 'authenticated') {
    return <Navigate to={location.state?.from?.pathname ?? HOME_BY_ROLE[role] ?? '/'} replace />;
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError(null);
    setSubmitting(true);
    try {
      await login(form.email, form.password); // al autenticarse, el redirect de arriba lleva al destino
    } catch (e) {
      setError(e.message);
    } finally {
      setSubmitting(false);
    }
  }

  const update = (field) => (event) => setForm({ ...form, [field]: event.target.value });

  return (
    <div className="auth-page">
      <form className="card" onSubmit={handleSubmit}>
        <h1>Iniciar sesión</h1>
        {location.state?.registered && <p className="success" role="status">Tu cuenta fue creada. Ya puedes iniciar sesión.</p>}
        <label htmlFor="email">Correo electrónico</label>
        <input id="email" type="email" value={form.email} onChange={update('email')} required autoComplete="username" />
        <label htmlFor="password">Contraseña</label>
        <input id="password" type="password" value={form.password} onChange={update('password')} required autoComplete="current-password" />
        {error && <p className="error" role="alert">{error}</p>}
        <button type="submit" disabled={submitting}>{submitting ? 'Ingresando…' : 'Ingresar'}</button>
        <p className="muted">¿No tienes cuenta? <Link to="/registro">Regístrate como paciente</Link></p>
        {USE_MOCKS && (
          <aside className="hint">
            <strong>Datos simulados.</strong> Paciente: paciente@demo.com · Recepción: recepcion@demo.com · Clave: Clave123*
          </aside>
        )}
      </form>
    </div>
  );
}
