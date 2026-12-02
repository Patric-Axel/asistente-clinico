import { api } from '../../api';
import AsyncView from '../../components/AsyncView';
import { formatDateTime } from '../../components/format';
import { useAsync } from '../../hooks/useAsync';

export default function AppointmentsAdminPage() {
  const state = useAsync(() => api.admin.listAppointments(), []);
  return (
    <section>
      <h1>Citas</h1>
      <AsyncView state={state}>
        {(page) => (
          <table>
            <thead><tr><th>Paciente</th><th>Doctor</th><th>Inicio</th><th>Estado</th></tr></thead>
            <tbody>
              {page.content.map((a) => (
                <tr key={a.appointmentId}>
                  <td>{a.patient}</td><td>{a.doctor}</td><td>{formatDateTime(a.startAt)}</td>
                  <td><span className={`badge ${a.status.toLowerCase()}`}>{a.status}</span></td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </AsyncView>
    </section>
  );
}
