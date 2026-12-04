import { api } from '../../api';
import AsyncView from '../../components/AsyncView';
import { useAsync } from '../../hooks/useAsync';

export default function ProfilePage() {
  const state = useAsync(() => api.patients.me(), []);
  return (
    <section className="page-stack">
      <div className="page-heading">
        <div>
          <p className="eyebrow">TUS DATOS</p>
          <h1>Mi perfil</h1>
          <p className="page-description">Tu información personal, siempre a mano.</p>
        </div>
        <span className="heading-illustration profile-illustration" aria-hidden="true">◉</span>
      </div>
      <AsyncView state={state}>
        {(p) => (
          <div className="profile-card">
            <div className="profile-card-heading">
              <span className="profile-avatar" aria-hidden="true">{p.firstName?.[0]}{p.lastName?.[0]}</span>
              <div><h2>{p.firstName} {p.lastName}</h2><p className="muted">Paciente</p></div>
            </div>
            <dl className="profile-details">
              <div><dt>Documento de identidad</dt><dd>{p.dni}</dd></div>
              <div><dt>Teléfono</dt><dd>{p.phone ?? 'Aún no registrado'}</dd></div>
              <div><dt>Correo electrónico</dt><dd>{p.email}</dd></div>
            </dl>
          </div>
        )}
      </AsyncView>
    </section>
  );
}
