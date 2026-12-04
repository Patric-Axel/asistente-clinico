import { api } from '../../api';
import AsyncView from '../../components/AsyncView';
import { formatSchedules } from '../../components/format';
import { useAsync } from '../../hooks/useAsync';

export default function DoctorsAdminPage() {
  // El formulario para registrar doctores se implementa en la semana 2 (tarea S2-11).
  const state = useAsync(() => api.admin.listDoctors(), []);
  return (
    <section className="page-stack">
      <div className="page-heading">
        <div><p className="eyebrow">EQUIPO MÉDICO</p><h1>Doctores</h1><p className="page-description">Consulta los especialistas y sus horarios de atención.</p></div>
        <span className="heading-illustration doctor-illustration" aria-hidden="true">✚</span>
      </div>
      <AsyncView state={state}>
        {(page) => page.content.length ? (
          <div className="table-card"><div className="table-heading"><div><h2>Equipo de atención</h2><p>{page.totalElements} especialistas registrados</p></div><span className="table-count">{page.content.length} en esta vista</span></div>
            <div className="table-scroll"><table><thead><tr><th>Nombre</th><th>Especialidad</th><th>Horario de atención</th></tr></thead>
              <tbody>{page.content.map((doctor) => <tr key={doctor.doctorId}><td><strong>{doctor.fullName}</strong></td><td><span className="specialty-pill">{doctor.specialty}</span></td><td>{formatSchedules(doctor.schedules)}</td></tr>)}</tbody>
            </table></div>
          </div>
        ) : <div className="empty-state"><span aria-hidden="true">✚</span><h2>Aún no hay doctores registrados</h2><p>Los nuevos registros aparecerán aquí.</p></div>}
      </AsyncView>
    </section>
  );
}
