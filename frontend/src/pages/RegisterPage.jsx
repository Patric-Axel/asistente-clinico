import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';

const EMPTY = { email: '', password: '' };

export default function RegisterPage() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState(EMPTY);
  const [error, setError] = useState(null);
  const [details, setDetails] = useState([]);
  const [submitting, setSubmitting] = useState(false);

  async function handleSubmit(event) {
    event.preventDefault();
    setError(null);
    setDetails([]);
    setSubmitting(true);
    try {
      await register({ email: form.email.trim(), password: form.password });
      navigate('/login', { replace: true, state: { registered: true } });
    } catch (e) {
      setError(e.message);
      setDetails(e.details ?? []);
    } finally {
      setSubmitting(false);
    }
  }

  const update = (field) => (event) => setForm({ ...form, [field]: event.target.value });

  return (
    <div className="auth-page">
      <form className="card" onSubmit={handleSubmit}>
        <h1>Registro de paciente</h1>
        <p className="muted">Crea una cuenta de paciente para acceder al sistema.</p>
        <label htmlFor="email">Correo electrónico</label>
        <input id="email" type="email" value={form.email} onChange={update('email')} required maxLength={120} autoComplete="email" />
        <label htmlFor="password">Contraseña (8 a 72 caracteres)</label>
        <input id="password" type="password" value={form.password} onChange={update('password')} required minLength={8} maxLength={72} autoComplete="new-password" />
        {error && <p className="error" role="alert">{error}</p>}
        {details.length > 0 && (
          <ul className="error">{details.map((detail, index) => <li key={`${detail.field}-${index}`}>{detail.message}</li>)}</ul>
        )}
        <button type="submit" disabled={submitting}>{submitting ? 'Registrando…' : 'Registrarme'}</button>
        <p className="muted">¿Ya tienes cuenta? <Link to="/login">Inicia sesión</Link></p>
      </form>
    </div>
  );
}
