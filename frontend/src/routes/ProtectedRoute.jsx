import { Navigate, Outlet, useLocation } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';

/** Protege un grupo de rutas: exige sesión y, opcionalmente, uno de los roles indicados. */
export default function ProtectedRoute({ roles }) {
  const { status, role } = useAuth();
  const location = useLocation();

  if (status === 'loading') return <p className="muted centered" role="status">Cargando…</p>;
  if (status === 'anonymous') return <Navigate to="/login" replace state={{ from: location }} />;
  if (roles && !roles.includes(role)) return <Navigate to="/403" replace />;
  return <Outlet />;
}
