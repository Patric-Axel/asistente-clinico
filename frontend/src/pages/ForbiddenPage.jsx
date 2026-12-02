import { Link } from 'react-router-dom';

export default function ForbiddenPage() {
  return (
    <div className="auth-page">
      <div className="card">
        <h1>Acceso denegado</h1>
        <p>No tienes permisos para ver esta página.</p>
        <Link to="/">Volver al inicio</Link>
      </div>
    </div>
  );
}
