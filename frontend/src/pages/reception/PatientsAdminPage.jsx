import { api } from '../../api';
import AsyncView from '../../components/AsyncView';
import { useAsync } from '../../hooks/useAsync';

export default function PatientsAdminPage() {
  const state = useAsync(() => api.admin.listPatients(), []);
  return (
    <section className="page-stack">
      <div className="page-heading">
        <div><p className="eyebrow">ATENCIÓN A PACIENTES</p><h1>Pacientes</h1><p className="page-description">Consulta los pacientes registrados en la clínica.</p></div>
        <span className="heading-illustration profile-illustration" aria-hidden="true">◉</span>
      </div>
      <AsyncView state={state}>
        {(page) => page.content.length ? (
          <div className="table-card"><div className="table-heading"><div><h2>Directorio de pacientes</h2><p>{page.totalElements} pacientes registrados</p></div><span className="table-count">{page.content.length} en esta vista</span></div>
            <div className="table-scroll"><table><thead><tr><th>DNI</th><th>Nombre</th><th>Teléfono</th></tr></thead>
              <tbody>{page.content.map((patient) => <tr key={patient.id}><td className="data-mono">{patient.dni}</td><td><strong>{patient.firstName} {patient.lastName}</strong></td><td>{patient.phone ?? '—'}</td></tr>)}</tbody>
            </table></div>
          </div>
        ) : <div className="empty-state"><span aria-hidden="true">◉</span><h2>Aún no hay pacientes registrados</h2><p>Los nuevos registros aparecerán aquí.</p></div>}
      </AsyncView>
    </section>
  );
}
