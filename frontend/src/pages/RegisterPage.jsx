import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';

const EMPTY = {
  email: '', dni: '', firstName: '', lastName: '', phone: '', password: '', confirmPassword: '',
};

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
      if (form.password !== form.confirmPassword) {
        setError('La confirmación debe coincidir con la contraseña.');
        return;
      }
      await register({
        email: form.email.trim(),
        dni: form.dni.trim(),
        first_name: form.firstName.trim(),
        last_name: form.lastName.trim(),
        phone: form.phone.trim(),
        password: form.password,
        confirm_password: form.confirmPassword,
      });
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
        <label htmlFor="dni">DNI (8 dígitos)</label>
        <input id="dni" type="text" value={form.dni} onChange={update('dni')} required pattern="[0-9]{8}" maxLength={8} inputMode="numeric" autoComplete="off" />
        <label htmlFor="firstName">Nombre</label>
        <input id="firstName" type="text" value={form.firstName} onChange={update('firstName')} required maxLength={80} autoComplete="given-name" />
        <label htmlFor="lastName">Apellido</label>
        <input id="lastName" type="text" value={form.lastName} onChange={update('lastName')} required maxLength={80} autoComplete="family-name" />
        <label htmlFor="phone">Celular</label>
        <input id="phone" type="tel" value={form.phone} onChange={update('phone')} required pattern="(?=.*[0-9])[0-9+() -]{7,20}" maxLength={20} autoComplete="tel" />
        <label htmlFor="password">Contraseña (8 a 72 caracteres)</label>
        <input id="password" type="password" value={form.password} onChange={update('password')} required minLength={8} maxLength={72} autoComplete="new-password" />
        <label htmlFor="confirmPassword">Confirmar contraseña</label>
        <input id="confirmPassword" type="password" value={form.confirmPassword} onChange={update('confirmPassword')} required minLength={8} maxLength={72} autoComplete="new-password" />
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
