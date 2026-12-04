import { api } from '../../api';
import AsyncView from '../../components/AsyncView';
import { formatDateTime } from '../../components/format';
import { useAsync } from '../../hooks/useAsync';

export default function AppointmentsAdminPage() {
  const state = useAsync(() => api.admin.listAppointments(), []);
  return (
    <section className="page-stack">
      <div className="page-heading">
        <div><p className="eyebrow">AGENDA DE LA CLÍNICA</p><h1>Citas</h1><p className="page-description">Revisa las reservas y citas de los pacientes.</p></div>
        <span className="heading-illustration appointments-illustration" aria-hidden="true">▦</span>
      </div>
      <AsyncView state={state}>
        {(page) => page.content.length ? (
          <div className="table-card"><div className="table-heading"><div><h2>Agenda</h2><p>{page.totalElements} citas y reservas</p></div><span className="table-count">{page.content.length} en esta vista</span></div>
            <div className="table-scroll"><table><thead><tr><th>Paciente</th><th>Doctor</th><th>Fecha y hora</th><th>Estado</th></tr></thead>
              <tbody>{page.content.map((appointment) => <tr key={appointment.appointmentId}><td><strong>{appointment.patient}</strong></td><td>{appointment.doctor}</td><td>{formatDateTime(appointment.startAt)}</td><td><span className={`status-badge ${appointment.status.toLowerCase()}`}>{appointment.status}</span></td></tr>)}</tbody>
            </table></div>
          </div>
        ) : <div className="empty-state"><span aria-hidden="true">▦</span><h2>La agenda está despejada</h2><p>Las citas de los pacientes aparecerán aquí.</p></div>}
      </AsyncView>
    </section>
  );
}
