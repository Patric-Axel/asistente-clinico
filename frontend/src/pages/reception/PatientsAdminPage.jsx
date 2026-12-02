import { api } from '../../api';
import AsyncView from '../../components/AsyncView';
import { useAsync } from '../../hooks/useAsync';

export default function PatientsAdminPage() {
  const state = useAsync(() => api.admin.listPatients(), []);
  return (
    <section>
      <h1>Pacientes</h1>
      <AsyncView state={state}>
        {(page) => (
          <table>
            <thead><tr><th>DNI</th><th>Nombre</th><th>Teléfono</th></tr></thead>
            <tbody>
              {page.content.map((p) => (
                <tr key={p.id}><td>{p.dni}</td><td>{p.firstName} {p.lastName}</td><td>{p.phone ?? '—'}</td></tr>
              ))}
            </tbody>
          </table>
        )}
      </AsyncView>
    </section>
  );
}
