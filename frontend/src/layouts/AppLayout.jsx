import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
import { USE_MOCKS } from '../config';

/** Estructura común de las interfaces por rol. */
export default function AppLayout({ title, links }) {
  const { logout, role } = useAuth();
  const navigate = useNavigate();

  async function handleLogout() {
    await logout();
    navigate('/login', { replace: true });
  }

  return (
    <div className="app-shell">
      <header className="topbar">
        <Link className="brand" to="/" aria-label="Clínica Serena, ir al inicio">
          <span className="brand-mark" aria-hidden="true">s</span>
          <span className="brand-copy"><strong>serena</strong><small>CLÍNICA · ATENCIÓN CERCANA</small></span>
        </Link>
        <div className="topbar-actions">
          {USE_MOCKS && <span className="demo-pill"><span aria-hidden="true">●</span> Demo</span>}
          <span className="role-pill">{role === 'RECEPCIONISTA' ? 'Recepción' : 'Paciente'}</span>
          <button type="button" className="logout-button" onClick={handleLogout}>Cerrar sesión</button>
        </div>
      </header>

      <div className="workspace">
        <aside className="sidebar">
          <p className="sidebar-label">{title}</p>
          <nav aria-label="Menú principal" className="primary-nav">
            {links.map((link) => (
              <NavLink key={link.to} to={link.to} className={({ isActive }) => `nav-link${isActive ? ' active' : ''}`}>
                <span className="nav-icon" aria-hidden="true">{link.icon}</span>
                <span>{link.label}</span>
                {link.to.endsWith('chat') && <span className="nav-dot" aria-label="Disponible" />}
              </NavLink>
            ))}
          </nav>
          <div className="sidebar-note">
            <span className="note-sparkle" aria-hidden="true">✦</span>
            <p>Estamos aquí para acompañarte en cada paso.</p>
          </div>
          <div className="sidebar-footer">Asistente Clínico-Administrativo</div>
        </aside>

        <main className="main-content">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
