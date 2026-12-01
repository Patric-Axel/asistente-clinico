import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';

const EMPTY = { email: '', password: '', dni: '', firstName: '', lastName: '', phone: '' };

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
      const body = { ...form, phone: form.phone || undefined };
      await register(body);
      navigate('/login', { replace: true });
    } catch (e) {
      setError(e.message);
      setDetails(e.details ?? []);
    } finally {
      setSubmitting(false);
    }
  }

  const update = (field) => (event) => setForm({ ...form, [field]: event.target.value });
  const field = (id, label, props = {}) => (
    <>
      <label htmlFor={id}>{label}</label>
      <input id={id} value={form[id]} onChange={update(id)} {...props} />
    </>
  );

  return (
    <div className="auth-page">
      <form className="card" onSubmit={handleSubmit}>
        <h1>Registro de paciente</h1>
        {field('firstName', 'Nombres', { required: true, maxLength: 80 })}
        {field('lastName', 'Apellidos', { required: true, maxLength: 80 })}
        {field('dni', 'DNI (8 dígitos)', { required: true, inputMode: 'numeric', pattern: '\\d{8}', maxLength: 8 })}
        {field('phone', 'Teléfono (opcional)', { type: 'tel', maxLength: 20 })}
        {field('email', 'Correo electrónico', { type: 'email', required: true, maxLength: 120 })}
        {field('password', 'Contraseña (8 a 72 caracteres)', { type: 'password', required: true, minLength: 8, maxLength: 72 })}
        {error && <p className="error" role="alert">{error}</p>}
        {details.length > 0 && (
          <ul className="error">{details.map((d) => <li key={d.field}>{d.field}: {d.message}</li>)}</ul>
        )}
        <button type="submit" disabled={submitting}>{submitting ? 'Registrando…' : 'Registrarme'}</button>
        <p className="muted">¿Ya tienes cuenta? <Link to="/login">Inicia sesión</Link></p>
      </form>
    </div>
  );
}
