import { api } from '../../api';
import AsyncView from '../../components/AsyncView';
import { useAsync } from '../../hooks/useAsync';

export default function ProfilePage() {
  const state = useAsync(() => api.patients.me(), []);
  return (
    <section>
      <h1>Mi perfil</h1>
      <AsyncView state={state}>
        {(p) => (
          <dl className="details">
            <dt>Nombre</dt><dd>{p.firstName} {p.lastName}</dd>
            <dt>DNI</dt><dd>{p.dni}</dd>
            <dt>Teléfono</dt><dd>{p.phone ?? '—'}</dd>
            <dt>Correo</dt><dd>{p.email}</dd>
          </dl>
        )}
      </AsyncView>
    </section>
  );
}
