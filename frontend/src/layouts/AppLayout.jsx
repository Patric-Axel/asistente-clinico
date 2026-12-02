import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';

/** Estructura común de las interfaces por rol: cabecera con cierre de sesión, menú lateral y contenido. */
export default function AppLayout({ title, links }) {
  const { logout } = useAuth();
  const navigate = useNavigate();

  async function handleLogout() {
    await logout();
    navigate('/login', { replace: true });
  }

  return (
    <div className="layout">
      <header className="topbar">
        <strong>{title}</strong>
        <button type="button" className="link-button" onClick={handleLogout}>Cerrar sesión</button>
      </header>
      <div className="layout-body">
        <nav className="sidebar" aria-label="Menú principal">
          {links.map((l) => (
            <NavLink key={l.to} to={l.to} className={({ isActive }) => (isActive ? 'active' : undefined)}>
              {l.label}
            </NavLink>
          ))}
        </nav>
        <main className="content"><Outlet /></main>
      </div>
    </div>
  );
}
